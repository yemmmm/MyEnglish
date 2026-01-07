"""
Word model
"""
from datetime import datetime
from app.models import db


class Word(db.Model):
    """Word table"""
    __tablename__ = 'words'

    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    english = db.Column(db.String(200), nullable=False)
    chinese = db.Column(db.String(200), nullable=False)
    phonetic = db.Column(db.String(100))
    example_sentence = db.Column(db.Text)
    difficulty = db.Column(db.Integer, default=1)  # 1-5
    mastery_level = db.Column(db.Integer, default=0)  # 0-100

    created_at = db.Column(db.DateTime, default=datetime.utcnow)
    updated_at = db.Column(db.DateTime, default=datetime.utcnow, onupdate=datetime.utcnow)

    # Relationships
    progress_records = db.relationship('LearningProgress', backref='word', cascade='all, delete-orphan')

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'user_id': self.user_id,
            'english': self.english,
            'chinese': self.chinese,
            'phonetic': self.phonetic,
            'example_sentence': self.example_sentence,
            'difficulty': self.difficulty,
            'mastery_level': self.mastery_level,
            'created_at': self.created_at.isoformat() if self.created_at else None,
            'updated_at': self.updated_at.isoformat() if self.updated_at else None
        }
