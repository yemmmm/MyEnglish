"""
Learning Progress model
"""
from datetime import datetime
from app.models import db


class LearningProgress(db.Model):
    """Learning progress table"""
    __tablename__ = 'learning_progress'

    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False)
    word_id = db.Column(db.Integer, db.ForeignKey('words.id'), nullable=False)

    correct_count = db.Column(db.Integer, default=0)
    incorrect_count = db.Column(db.Integer, default=0)
    last_review = db.Column(db.DateTime)
    next_review = db.Column(db.DateTime)

    # SM-2 algorithm parameters
    easiness_factor = db.Column(db.Float, default=2.5)
    interval = db.Column(db.Integer, default=1)  # days

    created_at = db.Column(db.DateTime, default=datetime.utcnow)

    # Unique constraint: each user has one progress record per word
    __table_args__ = (db.UniqueConstraint('user_id', 'word_id', name='unique_user_word'),)

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'user_id': self.user_id,
            'word_id': self.word_id,
            'correct_count': self.correct_count,
            'incorrect_count': self.incorrect_count,
            'last_review': self.last_review.isoformat() if self.last_review else None,
            'next_review': self.next_review.isoformat() if self.next_review else None,
            'easiness_factor': self.easiness_factor,
            'interval': self.interval,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }
