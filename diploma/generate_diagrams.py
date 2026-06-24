from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "diagrams"
OUT.mkdir(exist_ok=True)


BG = "#FFFFFF"
TEXT = "#111827"
MUTED = "#4B5563"
BLUE = "#DBEAFE"
BLUE_BORDER = "#2563EB"
GREEN = "#DCFCE7"
GREEN_BORDER = "#16A34A"
RED = "#FEE2E2"
RED_BORDER = "#DC2626"
YELLOW = "#FEF3C7"
YELLOW_BORDER = "#D97706"
GRAY = "#F3F4F6"
GRAY_BORDER = "#6B7280"
PURPLE = "#EDE9FE"
PURPLE_BORDER = "#7C3AED"


def font(size=24, bold=False):
    candidates = [
        "C:/Windows/Fonts/timesbd.ttf" if bold else "C:/Windows/Fonts/times.ttf",
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
    ]
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


F_TITLE = font(34, True)
F_H = font(26, True)
F = font(22)
F_SMALL = font(18)


def wrap_text(draw, text, max_width, fnt):
    words = text.split()
    lines = []
    current = ""
    for word in words:
        test = word if not current else f"{current} {word}"
        if draw.textbbox((0, 0), test, font=fnt)[2] <= max_width:
            current = test
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def centered_text(draw, box, text, fnt=F, fill=TEXT):
    x1, y1, x2, y2 = box
    lines = []
    for part in text.split("\n"):
        lines.extend(wrap_text(draw, part, x2 - x1 - 28, fnt))
    line_h = fnt.size + 6
    total_h = line_h * len(lines)
    y = y1 + ((y2 - y1) - total_h) / 2
    for line in lines:
        bbox = draw.textbbox((0, 0), line, font=fnt)
        x = x1 + ((x2 - x1) - (bbox[2] - bbox[0])) / 2
        draw.text((x, y), line, font=fnt, fill=fill)
        y += line_h


def draw_box(draw, box, text, fill=BLUE, outline=BLUE_BORDER, fnt=F, radius=18):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=3)
    centered_text(draw, box, text, fnt)


def draw_arrow(draw, start, end, fill=GRAY_BORDER, width=4):
    draw.line([start, end], fill=fill, width=width)
    sx, sy = start
    ex, ey = end
    dx = ex - sx
    dy = ey - sy
    if abs(dx) >= abs(dy):
        direction = 1 if dx >= 0 else -1
        points = [(ex, ey), (ex - 18 * direction, ey - 10), (ex - 18 * direction, ey + 10)]
    else:
        direction = 1 if dy >= 0 else -1
        points = [(ex, ey), (ex - 10, ey - 18 * direction), (ex + 10, ey - 18 * direction)]
    draw.polygon(points, fill=fill)


def title(draw, text):
    draw.text((60, 32), text, font=F_TITLE, fill=TEXT)


def save(img, name):
    path = OUT / name
    img.save(path, quality=95)
    return path


def use_case():
    img = Image.new("RGB", (1600, 1000), BG)
    d = ImageDraw.Draw(img)
    title(d, "Диаграмма вариантов использования")

    actors = {
        "Студент": (90, 230, 290, 330),
        "Преподаватель": (90, 520, 290, 620),
        "Редактор новостей": (90, 750, 290, 850),
    }
    for name, box in actors.items():
        draw_box(d, box, name, fill=GRAY, outline=GRAY_BORDER, fnt=F_H)

    system_box = (420, 120, 1480, 900)
    d.rounded_rectangle(system_box, radius=26, outline=GRAY_BORDER, width=3)
    d.text((455, 145), "Цифровая автоматизированная система университета", font=F_H, fill=TEXT)

    cases = [
        ("Авторизация", 500, 230, BLUE, BLUE_BORDER),
        ("Просмотр профиля\nи QR-кода", 820, 230, BLUE, BLUE_BORDER),
        ("Просмотр расписания", 1140, 230, BLUE, BLUE_BORDER),
        ("Просмотр оценок", 500, 430, GREEN, GREEN_BORDER),
        ("Управление оценками", 820, 430, GREEN, GREEN_BORDER),
        ("Открытие сессии\nпосещаемости", 1140, 430, YELLOW, YELLOW_BORDER),
        ("Отметка посещаемости", 500, 640, YELLOW, YELLOW_BORDER),
        ("Аналитика группы\nи зона риска", 820, 640, RED, RED_BORDER),
        ("Управление новостями", 1140, 640, PURPLE, PURPLE_BORDER),
    ]
    case_boxes = {}
    for text, x, y, fill, border in cases:
        box = (x, y, x + 240, y + 110)
        case_boxes[text] = box
        draw_box(d, box, text, fill=fill, outline=border)

    relations = [
        ("Студент", "Авторизация"),
        ("Студент", "Просмотр профиля\nи QR-кода"),
        ("Студент", "Просмотр расписания"),
        ("Студент", "Просмотр оценок"),
        ("Преподаватель", "Авторизация"),
        ("Преподаватель", "Просмотр профиля\nи QR-кода"),
        ("Преподаватель", "Управление оценками"),
        ("Преподаватель", "Открытие сессии\nпосещаемости"),
        ("Преподаватель", "Отметка посещаемости"),
        ("Преподаватель", "Аналитика группы\nи зона риска"),
        ("Редактор новостей", "Авторизация"),
        ("Редактор новостей", "Управление новостями"),
    ]
    for actor, case in relations:
        ab = actors[actor]
        cb = case_boxes[case]
        draw_arrow(d, (ab[2], (ab[1] + ab[3]) // 2), (cb[0], (cb[1] + cb[3]) // 2), fill="#9CA3AF", width=3)

    return save(img, "diagram_01_use_cases.png")


def architecture():
    img = Image.new("RGB", (1600, 1000), BG)
    d = ImageDraw.Draw(img)
    title(d, "Архитектура мобильного приложения")

    layers = [
        ("UI слой\nFragment + XML Layout\nНавигация, списки, диалоги", 160, 170, BLUE, BLUE_BORDER),
        ("ViewModel слой\nStateFlow + UiState\nОбработка действий пользователя", 500, 170, GREEN, GREEN_BORDER),
        ("Repository слой\nБизнес-правила\nИнтерфейсы и проверки", 840, 170, YELLOW, YELLOW_BORDER),
        ("Data Source слой\nIn-memory / Remote\nИсточник данных", 1180, 170, PURPLE, PURPLE_BORDER),
    ]
    boxes = []
    for text, x, y, fill, border in layers:
        box = (x, y, x + 260, y + 190)
        boxes.append(box)
        draw_box(d, box, text, fill=fill, outline=border)

    for a, b in zip(boxes, boxes[1:]):
        draw_arrow(d, (a[2], 265), (b[0], 265), fill=GRAY_BORDER)

    lower = [
        ("Модели домена\nUser, Schedule, Grade,\nAttendanceSession,\nAttendanceSummary", 330, 530, GRAY, GRAY_BORDER),
        ("DTO и API контракты\nAttendanceSessionDto,\nAttendanceRecordDto,\nQrIdentityPayloadDto", 760, 530, GRAY, GRAY_BORDER),
        ("Backend-ready слой\nRetrofit API,\nRemoteAttendanceDataSource", 1190, 530, GRAY, GRAY_BORDER),
    ]
    for text, x, y, fill, border in lower:
        draw_box(d, (x, y, x + 300, y + 180), text, fill=fill, outline=border)

    draw_arrow(d, (970, 360), (910, 530), fill=GRAY_BORDER)
    draw_arrow(d, (1310, 360), (1340, 530), fill=GRAY_BORDER)
    d.text((180, 830), "Принцип: интерфейс не зависит от конкретного источника данных, поэтому in-memory реализация может быть заменена backend-сервисом.", font=F_H, fill=MUTED)
    return save(img, "diagram_02_architecture.png")


def data_model():
    img = Image.new("RGB", (1800, 1200), BG)
    d = ImageDraw.Draw(img)
    title(d, "Логическая модель данных")

    entities = {
        "User\nid\nemail\nname\nrole\ngroup\nmanagedGroups": (90, 140, 390, 380, BLUE, BLUE_BORDER),
        "Schedule\nid\nsubject\ntime\nteacher\nroom\ngroup": (750, 140, 1050, 380, GREEN, GREEN_BORDER),
        "Grade\nid\nstudentId\nsubject\nscore": (90, 520, 390, 720, YELLOW, YELLOW_BORDER),
        "News\nid\ntitle\ncontent\ndate": (750, 520, 1050, 720, PURPLE, PURPLE_BORDER),
        "AttendanceSession\nid\nscheduleId\nsubject\ngroup\nteacherId\nlessonDate\nstate": (1280, 140, 1660, 420, RED, RED_BORDER),
        "AttendanceRecord\nid\nsessionId\nstudentId\nstatus\nsource\nmarkedAt": (1280, 620, 1660, 880, RED, RED_BORDER),
        "AttendanceSummary\ntotalSessions\npresentCount\nlateCount\nabsentCount\nattendancePercent\nriskLevel": (560, 850, 980, 1110, GRAY, GRAY_BORDER),
    }
    rects = {}
    for text, (x1, y1, x2, y2, fill, border) in entities.items():
        rects[text.split("\n")[0]] = (x1, y1, x2, y2)
        draw_box(d, (x1, y1, x2, y2), text, fill=fill, outline=border, fnt=F_SMALL, radius=14)

    def mid_right(name):
        b = rects[name]
        return (b[2], (b[1] + b[3]) // 2)

    def mid_left(name):
        b = rects[name]
        return (b[0], (b[1] + b[3]) // 2)

    draw_arrow(d, mid_right("User"), mid_left("Grade"))
    d.text((405, 560), "1:N", font=F_SMALL, fill=MUTED)
    draw_arrow(d, mid_right("Schedule"), mid_left("AttendanceSession"))
    d.text((1080, 250), "1:N", font=F_SMALL, fill=MUTED)
    draw_arrow(d, (1470, 420), (1470, 620))
    d.text((1490, 510), "1:N", font=F_SMALL, fill=MUTED)
    draw_arrow(d, (1280, 750), (390, 270), fill="#9CA3AF", width=3)
    d.text((790, 470), "studentId", font=F_SMALL, fill=MUTED)
    draw_arrow(d, (1280, 800), (980, 980), fill="#9CA3AF", width=3)
    d.text((1080, 900), "агрегация", font=F_SMALL, fill=MUTED)

    return save(img, "diagram_03_data_model.png")


def attendance_sequence():
    img = Image.new("RGB", (1800, 1100), BG)
    d = ImageDraw.Draw(img)
    title(d, "Последовательность работы с сессией посещаемости")

    actors = [
        ("Преподаватель", 170),
        ("AttendanceSessionFragment", 520),
        ("AttendanceSessionViewModel", 900),
        ("AttendanceRepository", 1270),
        ("AttendanceDataSource", 1600),
    ]
    for name, x in actors:
        draw_box(d, (x - 130, 130, x + 130, 210), name, fill=BLUE if x < 700 else GREEN if x < 1100 else YELLOW, outline=BLUE_BORDER if x < 700 else GREEN_BORDER if x < 1100 else YELLOW_BORDER, fnt=F_SMALL)
        d.line([(x, 210), (x, 980)], fill="#D1D5DB", width=3)

    steps = [
        (170, 520, 280, "Нажимает\n«Посещаемость»"),
        (520, 900, 360, "Передает scheduleId"),
        (900, 1270, 440, "startOrResumeSession()"),
        (1270, 1600, 520, "getOrCreateSession()"),
        (1600, 1270, 600, "AttendanceSession"),
        (1270, 900, 680, "студенты + записи + аналитика"),
        (900, 520, 760, "UiState"),
        (520, 170, 840, "Экран сессии"),
        (170, 520, 920, "Выбор статуса"),
    ]
    for sx, ex, y, label in steps:
        draw_arrow(d, (sx, y), (ex, y), fill=GRAY_BORDER, width=4)
        centered_text(d, (min(sx, ex) + 20, y - 60, max(sx, ex) - 20, y - 8), label, fnt=F_SMALL, fill=MUTED)

    return save(img, "diagram_04_attendance_sequence.png")


def backend_scheme():
    img = Image.new("RGB", (1600, 1000), BG)
    d = ImageDraw.Draw(img)
    title(d, "Схема будущей серверной интеграции")

    boxes = [
        ("Android приложение\nUI + ViewModel", (120, 260, 420, 430), BLUE, BLUE_BORDER),
        ("Repository\nинтерфейсы бизнес-логики", (520, 260, 820, 430), GREEN, GREEN_BORDER),
        ("RemoteDataSource\nRetrofit", (920, 260, 1220, 430), YELLOW, YELLOW_BORDER),
        ("REST API backend\nKtor / Spring", (920, 590, 1220, 760), PURPLE, PURPLE_BORDER),
        ("База данных\nPostgreSQL", (520, 590, 820, 760), GRAY, GRAY_BORDER),
    ]
    for text, box, fill, border in boxes:
        draw_box(d, box, text, fill=fill, outline=border, fnt=F_H)

    draw_arrow(d, (420, 345), (520, 345))
    draw_arrow(d, (820, 345), (920, 345))
    draw_arrow(d, (1070, 430), (1070, 590))
    draw_arrow(d, (920, 675), (820, 675))
    draw_arrow(d, (820, 640), (920, 640))
    d.text((145, 495), "Клиент остается прежним при замене in-memory источника данных на удаленный API.", font=F_H, fill=MUTED)

    endpoints = [
        "POST /attendance/sessions",
        "GET /attendance/sessions/{id}",
        "POST /attendance/sessions/{id}/records",
        "POST /attendance/sessions/{id}/close",
        "GET /attendance/history",
        "GET /attendance/summary",
    ]
    d.text((130, 610), "Ключевые API-методы:", font=F_H, fill=TEXT)
    for i, endpoint in enumerate(endpoints):
        d.text((130, 655 + i * 42), endpoint, font=F, fill=MUTED)

    return save(img, "diagram_05_backend_scheme.png")


def main():
    paths = [
        use_case(),
        architecture(),
        data_model(),
        attendance_sequence(),
        backend_scheme(),
    ]
    for path in paths:
        print(path)


if __name__ == "__main__":
    main()
