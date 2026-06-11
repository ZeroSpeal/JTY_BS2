"""
Generate project summary PPT for 智能知识库问答系统.
Run: python generate_ppt.py
Output: 项目总结-智能知识库问答系统.pptx
"""
from pptx import Presentation
from pptx.util import Inches, Pt, Emu, Cm
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
import os

# ── Color Palette (dark blue-purple theme) ──
BG_DARK    = RGBColor(0x0F, 0x0F, 0x23)
BG_CARD    = RGBColor(0x1A, 0x1A, 0x35)
ACCENT     = RGBColor(0x7C, 0x8C, 0xF8)
ACCENT2    = RGBColor(0x6C, 0x5C, 0xE7)
WHITE      = RGBColor(0xE2, 0xE4, 0xF0)
MUTED      = RGBColor(0x94, 0x98, 0xB0)
GREEN      = RGBColor(0x67, 0xC2, 0x3A)
ORANGE     = RGBColor(0xE6, 0xA2, 0x3C)
DARK_SURFACE = RGBColor(0x1E, 0x1E, 0x3A)

PYTHON = "/c/Users/Jiao/AppData/Local/Programs/Python/Python312/python.exe"
prs = Presentation()
prs.slide_width  = Inches(13.333)
prs.slide_height = Inches(7.5)
W = prs.slide_width
H = prs.slide_height

# ── Helpers ──
def add_bg(slide, color=BG_DARK):
    bg = slide.background
    bg.fill.solid()
    bg.fill.fore_color.rgb = color

def add_rect(slide, l, t, w, h, color, radius=None):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, l, t, w, h)
    shape.fill.solid()
    shape.fill.fore_color.rgb = color
    shape.line.fill.background()
    if radius:
        shape.adjustments[0] = radius
    return shape

def add_text_box(slide, l, t, w, h, text, font_size=18, color=WHITE,
                 bold=False, align=PP_ALIGN.LEFT, font_name='Microsoft YaHei'):
    txBox = slide.shapes.add_textbox(l, t, w, h)
    tf = txBox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = text
    p.font.size = Pt(font_size)
    p.font.color.rgb = color
    p.font.bold = bold
    p.font.name = font_name
    p.alignment = align
    return txBox

def add_accent_bar(slide, l, t, w=Inches(0.06), h=Inches(0.5), color=ACCENT):
    shape = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, l, t, w, h)
    shape.fill.solid()
    shape.fill.fore_color.rgb = color
    shape.line.fill.background()
    return shape

def add_tech_tag(slide, l, t, text, color=ACCENT):
    """Small rounded pill tag"""
    tag = add_rect(slide, l, t, Inches(1.8), Inches(0.4), color, radius=0.3)
    tag.text_frame.paragraphs[0].text = text
    tag.text_frame.paragraphs[0].font.size = Pt(11)
    tag.text_frame.paragraphs[0].font.color.rgb = WHITE
    tag.text_frame.paragraphs[0].font.name = 'Microsoft YaHei'
    tag.text_frame.paragraphs[0].alignment = PP_ALIGN.CENTER
    return tag

def card(slide, l, t, w, h, title, items, icon="●"):
    """Create a card with title and bullet items"""
    body = add_rect(slide, l, t, w, h, BG_CARD, radius=0.04)
    # Title
    add_text_box(slide, l + Inches(0.3), t + Inches(0.2), w - Inches(0.6), Inches(0.4),
                 title, font_size=14, color=ACCENT, bold=True)
    # Items
    y = t + Inches(0.7)
    for item in items:
        add_text_box(slide, l + Inches(0.3), y, w - Inches(0.6), Inches(0.35),
                     f"{icon}  {item}", font_size=11, color=MUTED)
        y += Inches(0.32)
    return body

# ═══════════════════════════════════════════
# SLIDE 1: 封面
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])  # blank
add_bg(s)
# Decorative gradient shape
circle = add_rect(s, Inches(-2), Inches(-2), Inches(8), Inches(8),
                  RGBColor(0x2D, 0x2D, 0x60), radius=0.5)
circle2 = add_rect(s, Inches(9), Inches(3), Inches(6), Inches(6),
                   RGBColor(0x25, 0x25, 0x50), radius=0.5)

# Main title
add_text_box(s, Inches(1.5), Inches(1.8), Inches(10), Inches(1.0),
             "智能知识库问答系统", font_size=48, color=WHITE, bold=True)
# Subtitle
add_text_box(s, Inches(1.5), Inches(2.8), Inches(10), Inches(0.6),
             "基于 DeepSeek 大模型的 RAG 知识库问答平台", font_size=20, color=MUTED)
# Divider
add_rect(s, Inches(1.5), Inches(3.6), Inches(3), Inches(0.04), ACCENT)
# Author
add_text_box(s, Inches(1.5), Inches(4.0), Inches(5), Inches(0.5),
             "焦腾垚  ·  计算机专业  ·  课程设计项目", font_size=16, color=MUTED)
# Tech tags
tags = ["Vue 3", "Spring Boot 2.7", "DeepSeek API", "H2 Database",
        "Element Plus", "MyBatis-Plus", "SSE Streaming", "RAG"]
x = Inches(1.5)
y = Inches(4.8)
for tag_text in tags:
    add_tech_tag(s, x, y, tag_text)
    x += Inches(2.0)
    if x > Inches(11):
        x = Inches(1.5)
        y += Inches(0.55)

# ═══════════════════════════════════════════
# SLIDE 2: 项目概述
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "项目概述", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

# Stats cards
stats = [
    ("75", "Java 后端文件", "Spring Boot + MyBatis-Plus"),
    ("39", "前端源文件", "Vue 3 + Vite + Element Plus"),
    ("7,700+", "总代码行数", "前后端合计约 7700 行"),
    ("8", "功能模块", "AI对话 · 知识库 · 后台管理"),
]
x = Inches(0.8)
for i, (num, label, desc) in enumerate(stats):
    c = add_rect(s, x, Inches(2.0), Inches(2.8), Inches(2.2), BG_CARD, radius=0.04)
    add_text_box(s, x + Inches(0.3), Inches(2.2), Inches(2.2), Inches(0.7),
                 num, font_size=36, color=ACCENT, bold=True)
    add_text_box(s, x + Inches(0.3), Inches(2.9), Inches(2.2), Inches(0.4),
                 label, font_size=14, color=WHITE, bold=True)
    add_text_box(s, x + Inches(0.3), Inches(3.3), Inches(2.2), Inches(0.5),
                 desc, font_size=10, color=MUTED)
    x += Inches(3.0)

# Description
desc_text = (
    "本项目是一个面向个人和团队的知识库智能问答系统。用户上传文档构建专属知识库，"
    "AI 在回答问题时自动检索相关知识片段，结合大模型生成精准回答。"
    "系统支持多轮对话、SSE 流式输出、角色切换、暗色模式，并配有管理后台。"
)
add_text_box(s, Inches(0.8), Inches(4.8), Inches(11.5), Inches(1.2),
             desc_text, font_size=14, color=MUTED)

# Key highlights
add_text_box(s, Inches(0.8), Inches(5.6), Inches(5), Inches(0.4),
             "核心亮点", font_size=16, color=ACCENT, bold=True)
highlights = [
    "RAG 知识增强检索 — 中文 Bigram 分词 + SQL LIKE 多词 OR 匹配",
    "SSE 流式输出 — token 级别实时渲染，支持随时停止 / 重新生成",
    "多角色 System Prompt — 通用助手 / 编程专家 / 学习助手，Prompt 可自定义",
    "暗色模式 — 蓝紫太空主题，CSS 变量双主题无缝切换",
]
for i, h in enumerate(highlights):
    add_text_box(s, Inches(0.8), Inches(6.05 + i * 0.35), Inches(11.5), Inches(0.35),
                 f"▸ {h}", font_size=11, color=MUTED)

# ═══════════════════════════════════════════
# SLIDE 3: 技术架构
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "技术架构", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

# Architecture layers
layers = [
    ("展示层  Presentation", "Vue 3 + Vite 4.5\nElement Plus 2.4\nPinia 2.1 状态管理\nECharts 5.4 图表\nhighlight.js 代码高亮", ACCENT),
    ("网关层  Gateway", "JWT Token 认证\nRESTful API\nSSE 流式推送\nCORS 跨域配置", RGBColor(0x9D, 0xAB, 0xFF)),
    ("业务层  Business", "ChatService 对话编排\nKnowledgeService 知识检索\nPromptBuilder 提示词组装\nDeepSeekClient AI 调用", ACCENT2),
    ("数据层  Data", "H2 嵌入式数据库\nMyBatis-Plus ORM\n文件模式持久化\nMySQL 兼容语法", RGBColor(0x4F, 0x7C, 0xFF)),
]

y = Inches(1.6)
for i, (title, content, color) in enumerate(layers):
    # Layer block
    layer_w = Inches(11.5)
    layer_h = Inches(1.3)
    block = add_rect(s, Inches(0.8), y, layer_w, layer_h, BG_CARD, radius=0.04)
    # Colored left edge
    add_rect(s, Inches(0.8), y, Inches(0.08), layer_h, color)
    # Title
    add_text_box(s, Inches(1.2), y + Inches(0.1), Inches(3), Inches(0.35),
                 title, font_size=14, color=color, bold=True)
    # Content
    add_text_box(s, Inches(1.2), y + Inches(0.45), Inches(10), Inches(0.8),
                 content, font_size=11, color=MUTED)
    # Arrow between layers
    if i < len(layers) - 1:
        add_text_box(s, Inches(6.2), y + Inches(1.25), Inches(1), Inches(0.35),
                     "▼", font_size=14, color=MUTED, align=PP_ALIGN.CENTER)
    y += Inches(1.45)

# External services
add_text_box(s, Inches(0.8), y + Inches(0.1), Inches(5), Inches(0.4),
             "外部依赖", font_size=16, color=ACCENT, bold=True)
ext_services = [
    "DeepSeek API — OpenAI 兼容格式，支持 chat/completions 端点",
    "Apache PDFBox — PDF 文档文本解析",
    "Apache POI — Word (.doc/.docx) 文档文本解析",
]
for i, svc in enumerate(ext_services):
    add_text_box(s, Inches(0.8), y + Inches(0.5 + i * 0.3), Inches(11.5), Inches(0.3),
                 f"▸ {svc}", font_size=11, color=MUTED)

# ═══════════════════════════════════════════
# SLIDE 4: 功能模块
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "功能模块", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

modules = [
    ("AI 智能对话", ACCENT, [
        "多轮上下文记忆（40条历史）",
        "SSE 流式 token 级别实时输出",
        "支持随时停止 / 重新生成",
        "Markdown 渲染 + 代码语法高亮",
    ]),
    ("知识库 RAG", ACCENT2, [
        "PDF / TXT / DOC / DOCX 上传解析",
        "中文 Bigram 分词检索",
        "检索结果注入 System Prompt",
        "基于文档内容精准回答",
    ]),
    ("角色系统", RGBColor(0x9D, 0xAB, 0xFF), [
        "通用助手 / 编程专家 / 学习助手",
        "每个角色 System Prompt 可自定义",
        "运行时切换，立即生效",
        "API 配置热更新无需重启",
    ]),
    ("会话管理", RGBColor(0x4F, 0x7C, 0xFF), [
        "新建 / 重命名 / 删除会话",
        "搜索历史会话",
        "导出 Markdown 格式",
        "一键分享会话链接",
    ]),
    ("管理后台", GREEN, [
        "数据看板（ECharts 图表）",
        "用户管理",
        "聊天记录管理",
        "知识库文档管理",
    ]),
    ("暗色模式 & UI", ORANGE, [
        "蓝紫太空主题暗色模式",
        "CSS 变量双主题体系",
        "玻璃态浮动输入框",
        "胶囊开关 / 悬浮动效",
    ]),
]

x_positions = [Inches(0.8), Inches(4.4), Inches(8.0)]
y_positions = [Inches(1.5), Inches(4.6)]
idx = 0
for mod_name, mod_color, mod_items in modules:
    col = idx % 3
    row = idx // 3
    x = x_positions[col]
    y = y_positions[row]
    card_w = Inches(3.4)
    card_h = Inches(2.9)

    body = add_rect(s, x, y, card_w, card_h, BG_CARD, radius=0.04)
    # Colored top bar
    add_rect(s, x, y, card_w, Inches(0.06), mod_color)
    # Module title
    add_text_box(s, x + Inches(0.25), y + Inches(0.2), card_w - Inches(0.5), Inches(0.4),
                 mod_name, font_size=16, color=mod_color, bold=True)
    # Items
    iy = y + Inches(0.8)
    for item in mod_items:
        add_text_box(s, x + Inches(0.25), iy, card_w - Inches(0.5), Inches(0.35),
                     f"▸ {item}", font_size=11, color=MUTED)
        iy += Inches(0.38)
    idx += 1

# ═══════════════════════════════════════════
# SLIDE 5: 知识库 RAG 链路
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "知识库 RAG 检索链路", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

# Pipeline steps
steps = [
    ("📄", "文档上传", "用户上传 PDF/TXT/DOC/DOCX\n前端 multipart 表单提交\n后端验证文件类型和大小"),
    ("🔍", "文本解析", "PDFBox 解析 PDF\nApache POI 解析 Word\nUTF-8 读取纯文本\n内容截断至 100KB"),
    ("✂️", "Bigram 分词", "\"焦腾垚是谁\"\n→ 焦腾 | 腾垚 | 垚是 | 是谁\n多词 OR LIKE 匹配\n取 Top 3 相关文档"),
    ("🧩", "Prompt 注入", "【参考知识库内容】\n文档标题 + 内容片段\n\"请优先基于以上知识库\n内容回答问题...\""),
    ("🤖", "AI 生成", "组装完整 Messages\n→ DeepSeek API\n→ SSE 流式返回\n→ 前端实时渲染"),
]

x = Inches(0.5)
y = Inches(1.8)
step_w = Inches(2.3)
arrow_gap = Inches(0.15)

for i, (icon, title, desc) in enumerate(steps):
    # Step card
    card_body = add_rect(s, x, y, step_w, Inches(4.2), BG_CARD, radius=0.04)
    # Step number
    add_text_box(s, x + Inches(0.15), y + Inches(0.1), Inches(0.5), Inches(0.4),
                 f"0{i+1}", font_size=11, color=ACCENT, bold=True)
    # Icon
    add_text_box(s, x + Inches(0.4), y + Inches(0.5), Inches(1.5), Inches(0.6),
                 icon, font_size=32, align=PP_ALIGN.CENTER)
    # Title
    add_text_box(s, x + Inches(0.15), y + Inches(1.3), step_w - Inches(0.3), Inches(0.4),
                 title, font_size=14, color=WHITE, bold=True, align=PP_ALIGN.CENTER)
    # Description
    add_text_box(s, x + Inches(0.15), y + Inches(1.8), step_w - Inches(0.3), Inches(2.2),
                 desc, font_size=10, color=MUTED, align=PP_ALIGN.CENTER)

    # Arrow between steps
    if i < len(steps) - 1:
        arr_x = x + step_w + Inches(0.02)
        add_text_box(s, arr_x, y + Inches(1.8), Inches(0.25), Inches(0.4),
                     "→", font_size=20, color=ACCENT, align=PP_ALIGN.CENTER)

    x += step_w + arrow_gap

# Code snippet at bottom
code_text = (
    '// PromptBuilder.java — 知识注入核心逻辑\n'
    'if (knowledgeContext != null && !knowledgeContext.isEmpty()) {\n'
    '    systemPrompt += "\\n\\n【参考知识库内容】\\n" + knowledgeContext\n'
    '            + "\\n请优先基于以上知识库内容回答问题。";\n'
    '}'
)
code_box = add_rect(s, Inches(0.5), Inches(6.3), Inches(12.3), Inches(1.0), BG_CARD, radius=0.04)
add_text_box(s, Inches(0.8), Inches(6.35), Inches(11.7), Inches(0.9),
             code_text, font_size=9, color=MUTED, font_name='Consolas')

# ═══════════════════════════════════════════
# SLIDE 6: AI 对话特性
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "AI 对话特性", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

features = [
    ("SSE 流式输出", ACCENT,
     "基于 Server-Sent Events 协议，AI 回复以 token 粒度实时推送到前端。"
     "Spring Boot SseEmitter + DeepSeek stream=true，用户感知延迟大幅降低。"
     "前端 EventSource 接收 chunk 事件，逐字渲染到对话气泡。"),
    ("多轮上下文记忆", ACCENT2,
     "每次对话携带最近 40 条历史消息（Q&A 对），AI 能记住整个会话上下文。"
     "历史消息以 user/assistant 角色交替排列，错误回复自动过滤不污染上下文。"
     "新会话自动以首条提问的前 30 字作为标题。"),
    ("代码高亮 & Markdown", RGBColor(0x9D, 0xAB, 0xFF),
     "AI 回复支持完整 Markdown 渲染：标题、列表、表格、代码块等。"
     "代码块使用 highlight.js 自动语法高亮，支持 190+ 编程语言。"
     "暗色模式下代码背景自动切换为深色主题。"),
    ("停止 & 重新生成", RGBColor(0x4F, 0x7C, 0xFF),
     "流式输出中可随时点击「停止」按钮中断 AI 回复。"
     "停止后自动保存已回答部分，不会丢失内容。"
     "重新生成时使用相同问题重新请求 AI，获得不同回答。"),
]

fy = Inches(1.6)
for title, color, desc in features:
    # Left accent
    add_rect(s, Inches(0.8), fy, Inches(0.06), Inches(1.3), color)
    add_text_box(s, Inches(1.2), fy + Inches(0.05), Inches(4), Inches(0.4),
                 title, font_size=18, color=color, bold=True)
    add_text_box(s, Inches(1.2), fy + Inches(0.5), Inches(11), Inches(0.8),
                 desc, font_size=12, color=MUTED)
    fy += Inches(1.4)

# ═══════════════════════════════════════════
# SLIDE 7: UI 设计亮点
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "UI 设计亮点", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

ui_features = [
    ("CSS 变量双主题体系", ACCENT, [
        ":root / [data-theme='light'] — 明亮主题",
        "[data-theme='dark'] — 蓝紫太空暗色主题",
        "一键切换，所有组件即时响应",
    ]),
    ("暗色模式蓝紫太空配色", ACCENT2, [
        "背景: #0F0F23 → #1A1A35 渐变层次",
        "主色: #7C8CF8 柔和蓝紫",
        "边框: #3A3A60 低对比度，减少视觉疲劳",
    ]),
    ("玻璃态浮动输入框", RGBColor(0x9D, 0xAB, 0xFF), [
        "backdrop-filter: blur(16px) 毛玻璃效果",
        "半透明背景 + 微阴影，悬浮于内容之上",
        "暗色模式下半透明深色 + 紫色边框",
    ]),
    ("胶囊开关 & 微动效", RGBColor(0x4F, 0x7C, 0xFF), [
        "纯 CSS 胶囊 toggle，替代 Element Plus el-switch",
        "发送按钮 hover 浮起 + 点击涟漪反馈",
        "对话气泡渐入动画 + 打字指示器三点跳动",
    ]),
    ("响应式 & 无障碍", GREEN, [
        "Element Plus 全组件暗色覆盖",
        "自定义滚动条样式",
        ":focus-visible 键盘导航支持",
    ]),
]

x = Inches(0.8)
y = Inches(1.6)
card_w = Inches(3.8)
card_h = Inches(2.4)
for i, (title, color, items) in enumerate(ui_features):
    col = i % 3
    row = i // 3
    cx = x + col * (card_w + Inches(0.25))
    cy = y + row * (card_h + Inches(0.25))

    add_rect(s, cx, cy, card_w, card_h, BG_CARD, radius=0.04)
    add_rect(s, cx, cy, card_w, Inches(0.05), color)
    add_text_box(s, cx + Inches(0.3), cy + Inches(0.3), card_w - Inches(0.6), Inches(0.45),
                 title, font_size=15, color=color, bold=True)
    iy = cy + Inches(1.0)
    for item in items:
        add_text_box(s, cx + Inches(0.3), iy, card_w - Inches(0.6), Inches(0.3),
                     f"▸ {item}", font_size=10, color=MUTED)
        iy += Inches(0.32)

# ═══════════════════════════════════════════
# SLIDE 8: 总结与展望
# ═══════════════════════════════════════════
s = prs.slides.add_slide(prs.slide_layouts[6])
add_bg(s)
circle3 = add_rect(s, Inches(9), Inches(-1), Inches(6), Inches(5),
                   RGBColor(0x25, 0x25, 0x50), radius=0.5)

add_text_box(s, Inches(0.8), Inches(0.5), Inches(5), Inches(0.6),
             "总结与展望", font_size=32, color=WHITE, bold=True)
add_accent_bar(s, Inches(0.8), Inches(1.1))

# Summary
add_text_box(s, Inches(0.8), Inches(1.5), Inches(8), Inches(0.4),
             "项目收获", font_size=20, color=ACCENT, bold=True)
summary_items = [
    "掌握了前后端分离项目的完整开发流程：Vue 3 → Spring Boot → DeepSeek API",
    "深入理解了 RAG（检索增强生成）的核心原理：文档解析 → 分词检索 → Prompt 注入",
    "实践了 SSE 流式输出的前后端实现：SseEmitter → EventSource → 逐字渲染",
    "学习了 CSS 变量驱动的双主题体系，实现了暗色模式无缝切换",
    "积累了 AI 应用开发经验：System Prompt 工程、多角色设计、对话历史管理",
]
for i, item in enumerate(summary_items):
    add_text_box(s, Inches(0.8), Inches(2.1 + i * 0.35), Inches(7.5), Inches(0.35),
                 f"✓  {item}", font_size=12, color=MUTED)

# Future
add_text_box(s, Inches(0.8), Inches(4.1), Inches(8), Inches(0.4),
             "后续改进方向", font_size=20, color=ACCENT2, bold=True)
future_items = [
    ("向量检索", "引入 Embedding 模型 + Milvus/Redis 向量数据库，实现语义级别的相似度检索"),
    ("多模态知识库", "支持图片 OCR 识别、表格结构化提取，扩展知识来源"),
    ("用户权限增强", "RBAC 细粒度权限控制、OAuth2.0 第三方登录"),
    ("性能优化", "对话缓存、知识库增量索引、API 请求队列与限流"),
    ("部署运维", "Docker 容器化、CI/CD 流水线、Nginx 反向代理 + HTTPS"),
]
fy = Inches(4.7)
for title, desc in future_items:
    add_text_box(s, Inches(0.8), fy, Inches(2), Inches(0.35),
                 f"▸ {title}", font_size=13, color=WHITE, bold=True)
    add_text_box(s, Inches(2.8), fy, Inches(7), Inches(0.35),
                 desc, font_size=11, color=MUTED)
    fy += Inches(0.4)

# Thank you
add_text_box(s, Inches(4), Inches(6.3), Inches(5), Inches(0.6),
             "感谢观看", font_size=28, color=WHITE, bold=True, align=PP_ALIGN.CENTER)
add_text_box(s, Inches(4), Inches(6.8), Inches(5), Inches(0.4),
             "焦腾垚  ·  智能知识库问答系统  ·  2026", font_size=13, color=MUTED, align=PP_ALIGN.CENTER)

# ── Save ──
output_path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                           "项目总结-智能知识库问答系统.pptx")
prs.save(output_path)
print(f"PPT saved to: {output_path}")
