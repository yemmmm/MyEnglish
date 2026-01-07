"""
AI routes - placeholder for keyword extraction
"""
from flask import request, jsonify
from app.api.ai import ai_bp


@ai_bp.route('/extract-keywords', methods=['POST'])
def extract_keywords():
    """
    Extract keywords from text using Alibaba Qwen AI
    Placeholder for now
    """
    data = request.get_json()

    if not data or not data.get('text'):
        return jsonify({'success': False, 'message': '缺少文本内容'}), 400

    # TODO: Implement AI extraction using dashscope
    return jsonify({
        'success': True,
        'message': 'AI提取功能开发中...',
        'data': {
            'extracted_words': [],
            'total_count': 0
        }
    })
