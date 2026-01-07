"""
User model
"""
from datetime import datetime
from app.models import db
from werkzeug.security import generate_password_hash, check_password_hash


class User(db.Model):
    """User table"""
    __tablename__ = 'users'

    id = db.Column(db.Integer, primary_key=True)
    username = db.Column(db.String(80), unique=True, nullable=False)
    email = db.Column(db.String(120), unique=True, nullable=False)
    password_hash = db.Column(db.String(255), nullable=False)
    avatar_url = db.Column(db.String(255))

    # Third-party login
    auth_provider = db.Column(db.String(50))  # 'local', 'wechat', 'qq', etc.
    provider_id = db.Column(db.String(100))

    # Statistics
    total_words = db.Column(db.Integer, default=0)
    total_reviews = db.Column(db.Integer, default=0)
    current_streak = db.Column(db.Integer, default=0)
    last_active = db.Column(db.DateTime, default=datetime.utcnow)

    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # Relationships
    words = db.relationship('Word', backref='user', lazy='dynamic', cascade='all, delete-orphan')
    progress = db.relationship('LearningProgress', backref='user', cascade='all, delete-orphan')

    def set_password(self, password):
        """Hash and set password"""
        self.password_hash = generate_password_hash(password)

    def check_password(self, password):
        """Verify password"""
        return check_password_hash(self.password_hash, password)

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'username': self.username,
            'email': self.email,
            'avatar_url': self.avatar_url,
            'total_words': self.total_words,
            'total_reviews': self.total_reviews,
            'current_streak': self.current_streak,
            'last_active': self.last_active.isoformat() if self.last_active else None,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
