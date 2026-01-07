"""
Study Session model - Records study sessions for analytics and achievements
"""
from datetime import datetime
from app.models import db


class StudySession(db.Model):
    """Study Session table - tracks user study sessions"""
    __tablename__ = 'study_sessions'

    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey('users.id'), nullable=False, index=True)
    start_time = db.Column(db.DateTime, nullable=False, index=True)
    end_time = db.Column(db.DateTime)
    duration_seconds = db.Column(db.Integer, default=0)
    words_reviewed = db.Column(db.Integer, default=0)
    correct_count = db.Column(db.Integer, default=0)
    incorrect_count = db.Column(db.Integer, default=0)
    session_type = db.Column(db.String(20), nullable=False)  # 'learn', 'review', 'test'
    created_at = db.Column(db.DateTime, default=datetime.utcnow)

    # Relationships
    user = db.relationship('User', backref='study_sessions')

    __table_args__ = (
        db.Index('idx_study_session_user_start', 'user_id', 'start_time'),
    )

    @property
    def accuracy(self):
        """Calculate accuracy percentage"""
        total = self.correct_count + self.incorrect_count
        if total == 0:
            return 0.0
        return round((self.correct_count / total) * 100, 2)

    @property
    def is_active(self):
        """Check if session is still active (not ended)"""
        return self.end_time is None

    def to_dict(self):
        """Convert to dictionary"""
        return {
            'id': self.id,
            'user_id': self.user_id,
            'start_time': self.start_time.isoformat() if self.start_time else None,
            'end_time': self.end_time.isoformat() if self.end_time else None,
            'duration_seconds': self.duration_seconds,
            'words_reviewed': self.words_reviewed,
            'correct_count': self.correct_count,
            'incorrect_count': self.incorrect_count,
            'session_type': self.session_type,
            'accuracy': self.accuracy,
            'is_active': self.is_active,
            'created_at': self.created_at.isoformat() if self.created_at else None
        }

    def __repr__(self):
        return f'<StudySession user_id={self.user_id} type={self.session_type}>'
