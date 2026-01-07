"""
Main entry point for MyEnglish Flask server
"""
import os
from flask import Flask
from app import create_app

# Get configuration from environment
config_name = os.getenv('FLASK_ENV', 'development')

# Create app
app = create_app(config_name)


@app.route('/')
def index():
    """Health check endpoint"""
    return {
        'success': True,
        'message': 'MyEnglish API Server',
        'version': '1.0.0'
    }


@app.route('/api/health')
def health():
    """Health check endpoint"""
    return {
        'success': True,
        'status': 'healthy'
    }


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
