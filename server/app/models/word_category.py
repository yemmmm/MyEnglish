"""
Word Category model
"""
from datetime import datetime
from app.models import db


class WordCategory(db.Model):
    """Word Category table - supports vocabulary tags and classification"""
    __tablename__ = 'word_categories'

    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=True)  # NULL for system categories
    name = db.Column(db.String(100), unique=True, nullable=False, index=True)
    description = db.Column(db.String(255))
    color = db.Column(db.String(7))  # Hex color code, e.g., #FF5733
    icon = db.Column(db.String(50))  # Icon name for UI
    is_system = db.Column(db.Boolean, default=False)  # System categories cannot be deleted
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

    # Relationships
    words = db.relationship('WordCategoryRelation', backref='category', cascade='all, delete-orphan')
    creator = db.relationship('User', backref='created_categories', foreign_keys=[user_id])

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'user_id': self.user_id,
            'name': self.name,
            'description': self.description,
            'color': self.color,
            'icon': self.icon,
            'is_system': self.is_system,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'word_count': len(self.words) if self.words else 0
        }

    def __repr__(self):
        return f'<WordCategory {self.name}>'
