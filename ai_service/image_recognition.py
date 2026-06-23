"""
AI图像识别脚本 - JSON输出版本
用于Java程序调用，返回JSON格式的识别结果
用法: python image_recognition.py <图片路径> [--json]
"""

import os
import sys
import json
import argparse
from PIL import Image, ImageDraw, ImageFont

# 商品分类关键词映射（用于关联商品数据库）
PRODUCT_KEYWORDS = {
    'laptop': ['笔记本', '电脑', '笔记本电', 'laptop', 'notebook', 'computer'],
    'phone': ['手机', '电话', '移动电', 'phone', 'cellular', 'mobile'],
    'tablet': ['平板', '平板电脑', 'tablet', 'ipad'],
    'keyboard': ['键盘', '键盘', 'keyboard'],
    'mouse': ['鼠标', '滑鼠', 'mouse'],
    'monitor': ['显示器', '屏幕', 'monitor', 'screen'],
    'clothes': ['衣服', '服装', '上衣', 'T恤', '衬衫', '外套', 'jersey', 'shirt', 'coat', 'jacket', 'dress'],
    'pants': ['裤子', '长裤', '牛仔', 'pants', 'jean', 'trousers'],
    'shoes': ['鞋', '运动鞋', '皮鞋', '凉鞋', 'shoes', 'sneaker', 'boot', 'sandal'],
    'bag': ['包', '背包', '手提包', '钱包', 'bag', 'backpack', 'handbag', 'purse'],
    'watch': ['手表', '腕表', 'watch'],
    'glasses': ['眼镜', '太阳镜', 'glasses', 'sunglasses', 'spectacles'],
    'food': ['食物', '水果', '苹果', '香蕉', '手机', '苹果手', 'apple', 'banana', 'pizza', 'cake'],
    'book': ['书', '书籍', 'book'],
    'electronics': ['电子', '电视', '电视', '相机', '音响', 'television', 'camera', 'speaker'],
    'furniture': ['家具', '桌子', '椅子', '床', '柜子', 'desk', 'chair', 'table', 'bed'],
    'cosmetics': ['化妆品', '口红', '香水', 'lipstick', 'makeup', 'perfume'],
    'toy': ['玩具', 'toy', 'doll', 'teddy'],
    'jewelry': ['珠宝', '首饰', '项链', '戒指', 'jewelry', 'necklace', 'ring'],
    'pet': ['宠物', '狗', '猫', 'dog', 'cat'],
    'plant': ['植物', '花', '盆栽', 'plant', 'flower', 'potted'],
    'sports': ['运动', '篮球', '足球', '羽毛球', 'sports', 'basketball', 'football'],
    'kitchen': ['厨房', '锅', '碗', '刀', '锅', 'kettle', 'pot', 'pan'],
    'headphones': ['耳机', '耳麦', '耳机', 'headphones', 'earphones']
}

# 英文到中文翻译字典
ENGLISH_TO_CHINESE = {
    # 电子设备
    'laptop': '笔记本电脑',
    'notebook': '笔记本电脑',
    'computer': '电脑',
    'phone': '手机',
    'mobile': '手机',
    'cell phone': '手机',
    'cellular': '手机',
    'tablet': '平板电脑',
    'ipad': 'iPad',
    'keyboard': '键盘',
    'mouse': '鼠标',
    'monitor': '显示器',
    'screen': '屏幕',
    'display': '显示屏',
    'headphones': '耳机',
    'earphones': '耳机',
    'headset': '耳麦',
    'speaker': '音响',
    'camera': '相机',
    'webcam': '摄像头',
    'television': '电视',
    'tv': '电视',
    'smartphone': '智能手机',
    'smart watch': '智能手表',
    'watch': '手表',
    'clock': '时钟',
    
    # 服装
    'shirt': '衬衫',
    't-shirt': 'T恤',
    'coat': '外套',
    'jacket': '夹克',
    'dress': '连衣裙',
    'pants': '裤子',
    'jeans': '牛仔裤',
    'trousers': '长裤',
    'shorts': '短裤',
    'shoes': '鞋子',
    'sneakers': '运动鞋',
    'boots': '靴子',
    'sandals': '凉鞋',
    'socks': '袜子',
    'hat': '帽子',
    'cap': '帽子',
    'glasses': '眼镜',
    'sunglasses': '太阳镜',
    'tie': '领带',
    'scarf': '围巾',
    'bag': '包',
    'backpack': '背包',
    'handbag': '手提包',
    'purse': '钱包',
    'wallet': '钱包',
    
    # 食物
    'food': '食物',
    'apple': '苹果',
    'banana': '香蕉',
    'orange': '橙子',
    'grape': '葡萄',
    'watermelon': '西瓜',
    'pizza': '披萨',
    'cake': '蛋糕',
    'bread': '面包',
    'rice': '米饭',
    'noodles': '面条',
    'hamburger': '汉堡',
    'hot dog': '热狗',
    'ice cream': '冰淇淋',
    'coffee': '咖啡',
    'tea': '茶',
    'drink': '饮料',
    'bottle': '瓶子',
    'cup': '杯子',
    'bowl': '碗',
    'plate': '盘子',
    
    # 家具
    'chair': '椅子',
    'table': '桌子',
    'desk': '书桌',
    'bed': '床',
    'sofa': '沙发',
    'couch': '沙发',
    'bench': '长椅',
    'bookshelf': '书架',
    'cabinet': '柜子',
    'wardrobe': '衣柜',
    'dresser': '梳妆台',
    
    # 玩具和运动
    'toy': '玩具',
    'ball': '球',
    'basketball': '篮球',
    'football': '足球',
    'soccer': '足球',
    'baseball': '棒球',
    'tennis': '网球',
    'racket': '球拍',
    'bat': '球棒',
    'doll': '玩偶',
    'teddy bear': '泰迪熊',
    'car': '汽车',
    'truck': '卡车',
    'bike': '自行车',
    'bicycle': '自行车',
    'skateboard': '滑板',
    
    # 美妆
    'makeup': '化妆品',
    'lipstick': '口红',
    'perfume': '香水',
    'cosmetics': '化妆品',
    'brush': '刷子',
    'mirror': '镜子',
    
    # 珠宝
    'jewelry': '珠宝',
    'necklace': '项链',
    'ring': '戒指',
    'earring': '耳环',
    'bracelet': '手链',
    'watch': '手表',
    
    # 宠物
    'dog': '狗',
    'cat': '猫',
    'pet': '宠物',
    'fish': '鱼',
    'bird': '鸟',
    
    # 植物
    'plant': '植物',
    'flower': '花',
    'tree': '树',
    'potted plant': '盆栽',
    
    # 厨房用品
    'pot': '锅',
    'pan': '平底锅',
    'kettle': '水壶',
    'knife': '刀',
    'spoon': '勺子',
    'fork': '叉子',
    'cup': '杯子',
    'bowl': '碗',
    
    # 其他
    'book': '书',
    'bookcase': '书架',
    'newspaper': '报纸',
    'magazine': '杂志',
    'pen': '笔',
    'pencil': '铅笔',
    'paper': '纸',
    'bag': '袋子',
    'box': '盒子',
    'umbrella': '雨伞',
    'suitcase': '行李箱',
    'luggage': '行李',
    'pillow': '枕头',
    'blanket': '毯子',
    'towel': '毛巾',
    'window': '窗户',
    'door': '门',
    'lamp': '灯',
    'light': '灯',
    'fan': '风扇',
    'air conditioner': '空调',
    'refrigerator': '冰箱',
    'oven': '烤箱',
    'microwave': '微波炉',
    'toaster': '烤面包机',
    'hair dryer': '吹风机',
    'washing machine': '洗衣机',
    'dryer': '烘干机'
}


def translate_to_chinese(label):
    """
    将英文标签翻译成中文
    
    Args:
        label: 英文标签
        
    Returns:
        中文翻译结果，如果没有找到翻译则返回原标签
    """
    label_lower = label.lower().strip()
    
    # 首先尝试精确匹配
    if label_lower in ENGLISH_TO_CHINESE:
        return ENGLISH_TO_CHINESE[label_lower]
    
    # 尝试单词匹配（处理包含多个单词的标签）
    words = label_lower.split()
    translated_words = []
    for word in words:
        if word in ENGLISH_TO_CHINESE:
            translated_words.append(ENGLISH_TO_CHINESE[word])
        else:
            translated_words.append(word)
    
    # 如果有部分翻译成功，返回组合结果
    if translated_words != words:
        return ' '.join(translated_words)
    
    # 如果完全没有匹配到，返回原标签
    return label

# 尝试导入不同的模型库
try:
    from transformers import pipeline, AutoImageProcessor, AutoModelForImageClassification
    TRANSFORMERS_AVAILABLE = True
except ImportError:
    TRANSFORMERS_AVAILABLE = False

try:
    import torch
    TORCH_AVAILABLE = True
except ImportError:
    TORCH_AVAILABLE = False

try:
    from ultralytics import YOLO
    ULTRALYTICS_AVAILABLE = True
except ImportError:
    ULTRALYTICS_AVAILABLE = False


def normalize_path(path):
    """统一路径格式"""
    if not path:
        return ""
    path = path.replace("/", os.sep).replace("\\\\", os.sep)
    while "\\" + os.sep in path:
        path = path.replace("\\" + os.sep, os.sep)
    return os.path.normpath(path)


def detect_with_transformers(image_path, top_k=5):
    """使用Hugging Face Transformers进行图像分类"""
    if not TRANSFORMERS_AVAILABLE or not TORCH_AVAILABLE:
        return None, "需要安装 transformers 和 torch 库"
    
    try:
        classifier = pipeline("image-classification", 
                             model="microsoft/resnet-50",
                             device=-1)
        
        results = classifier(image_path, top_k=top_k)
        
        detections = []
        for result in results:
            detections.append({
                'label': result['label'],
                'confidence': result['score']
            })
        
        return detections, "ResNet-50 模型"
    except Exception as e:
        return None, f"Transformers 错误: {str(e)}"


def detect_with_yolo(image_path, model_size='n', conf_threshold=0.25):
    """使用YOLO进行目标检测（支持CUDA加速）"""
    if not ULTRALYTICS_AVAILABLE or not TORCH_AVAILABLE:
        return None, None, "需要安装 ultralytics 和 torch 库"
    
    try:
        model_path = f"yolov8{model_size}.pt"
        model = YOLO(model_path)
        
        # 检查CUDA是否可用，如果可用则使用GPU加速
        device = 'cuda' if torch.cuda.is_available() else 'cpu'

        model.to(device)
        
        # 添加verbose=False禁用输出，确保只输出JSON
        results = model(image_path, conf=conf_threshold, verbose=False, device=device)
        
        detections = []
        for result in results:
            boxes = result.boxes
            for box in boxes:
                cls_id = int(box.cls[0])
                conf = float(box.conf[0])
                label = result.names[cls_id]
                
                x1, y1, x2, y2 = box.xyxy[0].tolist()
                
                detections.append({
                    'label': label,
                    'confidence': conf,
                    'bbox': [x1, y1, x2, y2]
                })
        
        return detections, results[0].plot(), "YOLOv8 模型"
    except Exception as e:
        return None, None, f"YOLO 错误: {str(e)}"


def get_product_keywords(labels):
    """从识别结果中提取商品关键词"""
    all_keywords = []
    
    for label in labels:
        label_lower = label.lower()
        
        # 遍历所有商品类别
        for category, keywords in PRODUCT_KEYWORDS.items():
            for keyword in keywords:
                keyword_lower = keyword.lower()
                if keyword_lower in label_lower or label_lower in keyword_lower:
                    all_keywords.append(keyword)
                    all_keywords.append(category)
    
    # 去重并返回
    return list(dict.fromkeys(all_keywords))


def recognize_image(image_path, json_output=False):
    """
    识别图片主函数
    
    Args:
        image_path: 图片路径
        json_output: 是否输出JSON格式
    
    Returns:
        dict: 包含识别结果的字典
    """
    path = normalize_path(image_path)
    
    if not os.path.exists(path):
        result = {
            'success': False,
            'error': f'图片文件不存在: {path}'
        }
        if json_output:
            print(json.dumps(result, ensure_ascii=False))
        return result
    
    result = {
        'success': False,
        'image_path': path,
        'detections': [],
        'labels': [],
        'chinese_labels': [],  # 中文翻译标签
        'product_keywords': [],
        'best_match': None,
        'best_match_chinese': None,  # 最佳匹配的中文翻译
        'error': None
    }
    
    # 优先使用YOLO
    if ULTRALYTICS_AVAILABLE and TORCH_AVAILABLE:
        detections, _, model_name = detect_with_yolo(path)
        if detections:
            result['detections'] = detections
            result['labels'] = [d['label'] for d in detections]
            # 添加中文翻译
            result['chinese_labels'] = [translate_to_chinese(d['label']) for d in detections]
            result['product_keywords'] = get_product_keywords(result['labels'])
            result['success'] = True
            result['model'] = model_name
            # 筛选置信度最高的结果
            top_detect = max(detections, key=lambda x: x["confidence"])
            result['best_match'] = top_detect['label']
            result['best_match_chinese'] = translate_to_chinese(top_detect['label'])
        else:
            result['error'] = 'YOLO未检测到物体'
    
    # 如果YOLO失败，使用Transformers
    if not result['success'] and TRANSFORMERS_AVAILABLE and TORCH_AVAILABLE:
        detections, model_name = detect_with_transformers(path)
        if detections:
            result['detections'] = detections
            result['labels'] = [d['label'] for d in detections]
            # 添加中文翻译
            result['chinese_labels'] = [translate_to_chinese(d['label']) for d in detections]
            result['product_keywords'] = get_product_keywords(result['labels'])
            result['success'] = True
            result['model'] = model_name
            # 筛选置信度最高的结果
            top_detect = max(detections, key=lambda x: x["confidence"])
            result['best_match'] = top_detect['label']
            result['best_match_chinese'] = translate_to_chinese(top_detect['label'])
        else:
            result['error'] = model_name
    
    # 如果都失败
    if not result['success']:
        result['error'] = result['error'] or '没有可用的识别模型，请安装: pip install transformers torch'
    
    # 输出结果
    if json_output:
        print(json.dumps(result, ensure_ascii=False))
    else:
        if result['success']:
            print(f"识别成功！使用模型: {result.get('model', '未知')}")
            print(f"\n检测到的物品:")
            for i, label in enumerate(result['labels'], 1):
                print(f"  {i}. {label}")
            print(f"\n商品关键词: {', '.join(result['product_keywords'][:5])}")
        else:
            print(f"识别失败: {result['error']}")
    
    return result


def main():
    parser = argparse.ArgumentParser(description='AI图像识别程序（JSON输出版本）')
    parser.add_argument('image', nargs='?', help='要识别的图片路径')
    parser.add_argument('--json', action='store_true', help='输出JSON格式结果')
    parser.add_argument('-m', '--model', choices=['yolo', 'transformers', 'auto'], 
                       default='auto', help='选择识别模型')
    parser.add_argument('-k', '--top-k', type=int, default=5, 
                       help='返回前k个结果')
    
    args = parser.parse_args()
    
    # 获取图片路径
    if args.image:
        image_path = normalize_path(args.image)
    else:
        print(json.dumps({'success': False, 'error': '请提供图片路径'}, ensure_ascii=False))
        sys.exit(1)
    
    # 执行识别
    recognize_image(image_path, json_output=args.json)


if __name__ == '__main__':
    main()
