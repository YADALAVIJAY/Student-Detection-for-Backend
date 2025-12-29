"""
Machine Learning Module for Anomaly Detection in Student QR Code Scans
"""

import pandas as pd
import numpy as np
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import LabelEncoder
import joblib
import mysql.connector
from datetime import datetime, timedelta
import warnings
warnings.filterwarnings('ignore')

class QRAnomalyDetector:
    def __init__(self):
        self.model = IsolationForest(contamination=0.1, random_state=42)
        self.label_encoders = {}
        
    def load_data_from_db(self):
        """
        Load scan data from MySQL database
        """
        try:
            # Database connection
            connection = mysql.connector.connect(
                host='localhost',
                database='student_detection',
                user='root',
                password='password'
            )
            
            # Query to fetch scan logs
            query = """
            SELECT college_pin, device_id, scan_time, location, status 
            FROM qr_scan_logs
            """
            
            # Load data into DataFrame
            df = pd.read_sql(query, connection)
            connection.close()
            
            return df
        except Exception as e:
            print(f"Error loading data from database: {e}")
            return None
    
    def preprocess_data(self, df):
        """
        Preprocess the data for ML training
        """
        # Convert scan_time to datetime
        df['scan_time'] = pd.to_datetime(df['scan_time'])
        
        # Sort by scan time
        df = df.sort_values('scan_time')
        
        # Feature engineering
        features = pd.DataFrame()
        
        # Group by college_pin
        for pin in df['college_pin'].unique():
            pin_data = df[df['college_pin'] == pin].copy()
            
            # Calculate time gaps between consecutive scans
            pin_data = pin_data.sort_values('scan_time')
            pin_data['time_diff'] = pin_data['scan_time'].diff().dt.total_seconds().fillna(0)
            
            # Count scans per device
            device_counts = pin_data['device_id'].value_counts().to_dict()
            pin_data['device_scan_count'] = pin_data['device_id'].map(device_counts)
            
            # Count scans per location
            location_counts = pin_data['location'].value_counts().to_dict()
            pin_data['location_scan_count'] = pin_data['location'].map(location_counts)
            
            # Encode categorical variables
            for col in ['device_id', 'location']:
                if col not in self.label_encoders:
                    self.label_encoders[col] = LabelEncoder()
                    pin_data[f'{col}_encoded'] = self.label_encoders[col].fit_transform(pin_data[col])
                else:
                    pin_data[f'{col}_encoded'] = self.label_encoders[col].transform(pin_data[col])
            
            # Select features for training
            pin_features = pin_data[['time_diff', 'device_scan_count', 'location_scan_count', 'device_id_encoded', 'location_encoded']].copy()
            pin_features['college_pin'] = pin
            
            if len(features) == 0:
                features = pin_features
            else:
                features = pd.concat([features, pin_features], ignore_index=True)
        
        return features
    
    def train_model(self, features):
        """
        Train the Isolation Forest model
        """
        # Prepare training data
        X = features.drop(['college_pin'], axis=1)
        
        # Handle missing values
        X = X.fillna(0)
        
        # Train the model
        self.model.fit(X)
        
        # Save the model
        joblib.dump(self.model, 'anomaly_detection_model.pkl')
        joblib.dump(self.label_encoders, 'label_encoders.pkl')
        
        print("Model trained and saved successfully!")
        
    def predict_anomalies(self, features):
        """
        Predict anomalies in the data
        """
        # Prepare data for prediction
        X = features.drop(['college_pin'], axis=1)
        X = X.fillna(0)
        
        # Predict anomalies
        predictions = self.model.predict(X)
        
        # Add predictions to features
        features['anomaly'] = predictions
        
        # Anomalies are labeled as -1, normal as 1
        anomalies = features[features['anomaly'] == -1]
        
        return anomalies
    
    def run_detection(self):
        """
        Main method to run the anomaly detection process
        """
        print("Loading data from database...")
        df = self.load_data_from_db()
        
        if df is None or df.empty:
            print("No data found in database")
            return
        
        print(f"Loaded {len(df)} records from database")
        
        print("Preprocessing data...")
        features = self.preprocess_data(df)
        
        if len(features) == 0:
            print("No features extracted")
            return
        
        print(f"Extracted {len(features)} feature records")
        
        print("Training model...")
        self.train_model(features)
        
        print("Detecting anomalies...")
        anomalies = self.predict_anomalies(features)
        
        print(f"Found {len(anomalies)} anomalous scans")
        
        # Save anomalies to database
        self.save_anomalies_to_db(anomalies)
        
        print("Anomaly detection completed!")
    
    def save_anomalies_to_db(self, anomalies):
        """
        Save detected anomalies to the suspicious_activity table
        """
        try:
            # Database connection
            connection = mysql.connector.connect(
                host='localhost',
                database='student_detection',
                user='root',
                password='password'
            )
            
            cursor = connection.cursor()
            
            # Insert anomalies
            for _, row in anomalies.iterrows():
                insert_query = """
                INSERT INTO suspicious_activity (college_pin, reason, detected_time)
                VALUES (%s, %s, %s)
                """
                
                reason = "Anomalous scan pattern detected by ML model"
                detected_time = datetime.now()
                
                cursor.execute(insert_query, (row['college_pin'], reason, detected_time))
            
            connection.commit()
            cursor.close()
            connection.close()
            
            print(f"Saved {len(anomalies)} anomalies to database")
            
        except Exception as e:
            print(f"Error saving anomalies to database: {e}")

def main():
    """
    Main function to run the anomaly detection
    """
    detector = QRAnomalyDetector()
    detector.run_detection()

if __name__ == "__main__":
    main()