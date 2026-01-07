"""
Flask application factory for MyEnglish server
"""
from flask import Flask
from flask_cors import CORS
from flask_migrate import Migrate
from flask_jwt_extended import JWTManager
from config import config

# Initialize extensions
db = None
migrate = None
jwt = None


def create_app(config_name='development'):
    """
    Application factory
    """
    global db, migrate, jwt

    app = Flask(__name__)
    app.config.from_object(config[config_name])

    # Initialize extensions
    from app.models import db
    migrate = Migrate(app, db)
    jwt = JWTManager(app)
    CORS(app, resources={r"/api/*": {"origins": "*"}})

    # Register blueprints
    from app.api.auth import auth_bp
    from app.api.words import words_bp
    from app.api.users import users_bp
    from app.api.ai import ai_bp

    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(words_bp, url_prefix='/api/words')
    app.register_blueprint(users_bp, url_prefix='/api/users')
    app.register_blueprint(ai_bp, url_prefix='/api/ai')

    # Create database tables
    with app.app_context():
        db.create_all()

    return app
