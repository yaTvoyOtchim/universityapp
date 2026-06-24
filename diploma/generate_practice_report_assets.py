from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "practice_report_assets"
DIAGRAMS = OUT / "diagrams"
WIREFRAMES = OUT / "wireframes"
DIAGRAMS.mkdir(parents=True, exist_ok=True)
WIREFRAMES.mkdir(parents=True, exist_ok=True)


BLACK = "#111111"
GRAY = "#666666"
LIGHT = "#F3F3F3"
WHITE = "#FFFFFF"


def font(size=24, bold=False):
    paths = [
        "C:/Windows/Fonts/timesbd.ttf" if bold else "C:/Windows/Fonts/times.ttf",
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
    ]
    for path in paths:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


F_TITLE = font(30, True)
F_H = font(22, True)
F = font(19)
F_SMALL = font(15)


def wrap(draw, text, width, fnt):
    lines = []
    for part in text.split("\n"):
        words = part.split()
        current = ""
        for word in words:
            test = word if not current else current + " " + word
            if draw.textbbox((0, 0), test, font=fnt)[2] <= width:
                current = test
            else:
                if current:
                    lines.append(current)
                current = word
        if current:
            lines.append(current)
    return lines or [""]


def text_center(draw, box, text, fnt=F, fill=BLACK):
    x1, y1, x2, y2 = box
    lines = wrap(draw, text, x2 - x1 - 22, fnt)
    line_h = fnt.size + 5
    y = y1 + ((y2 - y1) - line_h * len(lines)) / 2
    for line in lines:
        w = draw.textbbox((0, 0), line, font=fnt)[2]
        draw.text((x1 + ((x2 - x1) - w) / 2, y), line, font=fnt, fill=fill)
        y += line_h


def title(draw, text):
    draw.text((60, 36), text, font=F_TITLE, fill=BLACK)


def box(draw, xy, text, fnt=F, fill=WHITE, width=2):
    draw.rectangle(xy, fill=fill, outline=BLACK, width=width)
    text_center(draw, xy, text, fnt=fnt)


def ellipse(draw, xy, text, fnt=F_SMALL):
    draw.ellipse(xy, fill=WHITE, outline=BLACK, width=2)
    text_center(draw, xy, text, fnt=fnt)


def arrow(draw, start, end, width=2):
    draw.line([start, end], fill=BLACK, width=width)
    sx, sy = start
    ex, ey = end
    dx, dy = ex - sx, ey - sy
    if abs(dx) >= abs(dy):
        direction = 1 if dx >= 0 else -1
        pts = [(ex, ey), (ex - 13 * direction, ey - 7), (ex - 13 * direction, ey + 7)]
    else:
        direction = 1 if dy >= 0 else -1
        pts = [(ex, ey), (ex - 7, ey - 13 * direction), (ex + 7, ey - 13 * direction)]
    draw.polygon(pts, fill=BLACK)


def save(img, folder, name):
    path = folder / name
    img.save(path)
    return path


def use_cases():
    img = Image.new("RGB", (1600, 1050), WHITE)
    d = ImageDraw.Draw(img)
    title(d, "Диаграмма вариантов использования")
    d.rectangle((390, 130, 1510, 940), outline=BLACK, width=3)
    d.text((420, 150), "Цифровая автоматизированная система университета", font=F_H, fill=BLACK)

    actors = {"Студент": (115, 230), "Преподаватель": (115, 520), "Редактор новостей": (115, 780)}
    for name, (x, y) in actors.items():
        d.ellipse((x - 22, y - 62, x + 22, y - 18), outline=BLACK, width=2)
        d.line((x, y - 18, x, y + 45), fill=BLACK, width=2)
        d.line((x - 45, y + 3, x + 45, y + 3), fill=BLACK, width=2)
        d.line((x, y + 45, x - 40, y + 105), fill=BLACK, width=2)
        d.line((x, y + 45, x + 40, y + 105), fill=BLACK, width=2)
        text_center(d, (30, y + 120, 260, y + 170), name, F)

    cases = [
        ("Авторизация", 490, 230),
        ("Просмотр профиля", 790, 230),
        ("Расписание", 1090, 230),
        ("Оценки", 490, 455),
        ("Новости", 790, 455),
        ("Сессия посещаемости", 1090, 455),
        ("Отметка студентов", 490, 680),
        ("История посещаемости", 790, 680),
        ("Сводка группы", 1090, 680),
    ]
    centers = {}
    for text, x, y in cases:
        xy = (x, y, x + 250, y + 95)
        ellipse(d, xy, text)
        centers[text] = (x + 125, y + 48)
    for point in [centers["Авторизация"], centers["Просмотр профиля"], centers["Расписание"], centers["Оценки"], centers["Новости"], centers["История посещаемости"]]:
        d.line([(200, 315), point], fill=GRAY, width=2)
    for point in [centers["Авторизация"], centers["Просмотр профиля"], centers["Расписание"], centers["Оценки"], centers["Сессия посещаемости"], centers["Отметка студентов"], centers["Сводка группы"]]:
        d.line([(200, 605), point], fill=GRAY, width=2)
    for point in [centers["Авторизация"], centers["Новости"]]:
        d.line([(230, 865), point], fill=GRAY, width=2)
    save(img, DIAGRAMS, "diagram_01_use_cases.png")


def architecture():
    img = Image.new("RGB", (1600, 900), WHITE)
    d = ImageDraw.Draw(img)
    title(d, "Архитектура программной системы")
    layers = [
        ("Android-приложение\nXML-разметка, Fragment,\nNavigation", 90, 180),
        ("ViewModel\nсостояние экранов,\nобработка действий", 430, 180),
        ("Repository\nбизнес-правила,\nпроверки доступа", 770, 180),
        ("Data sources\nRemote API,\nлокальные данные", 1110, 180),
    ]
    prev = None
    for text, x, y in layers:
        b = (x, y, x + 280, y + 150)
        box(d, b, text, F)
        if prev:
            arrow(d, (prev[2], y + 75), (b[0], y + 75))
        prev = b
    lower = [
        ("REST API\nKtor, JWT", 460, 540),
        ("PostgreSQL\nреализованная БД", 790, 540),
        ("Инициализация данных\nтестовые записи", 1120, 540),
    ]
    for text, x, y in lower:
        box(d, (x, y, x + 260, y + 130), text, F)
    arrow(d, (1250, 330), (590, 540))
    arrow(d, (720, 605), (790, 605))
    arrow(d, (1050, 605), (1120, 605))
    d.text((120, 765), "Слои разделены так, чтобы интерфейс работал с готовой серверной базой данных через API.", font=F_H, fill=BLACK)
    save(img, DIAGRAMS, "diagram_02_architecture.png")


def database():
    img = Image.new("RGB", (1800, 1200), WHITE)
    d = ImageDraw.Draw(img)
    title(d, "ER-диаграмма реализованной базы данных")
    tables = {
        "users": (80, 135, ["id PK", "email", "password_hash", "name", "role", "group_name"]),
        "schedules": (560, 135, ["id PK", "subject", "lesson_time", "teacher_id FK", "room", "group_name"]),
        "news": (1120, 135, ["id PK", "title", "content", "created_at", "author_id FK"]),
        "grades": (80, 580, ["id PK", "student_id FK", "teacher_id FK", "subject", "score", "created_at"]),
        "attendance_sessions": (560, 580, ["id PK", "schedule_id FK", "teacher_id FK", "group_name", "lesson_date", "status"]),
        "attendance_records": (1120, 580, ["id PK", "session_id FK", "student_id FK", "status", "source", "marked_at"]),
    }
    rects = {}
    for name, (x, y, fields) in tables.items():
        w, h = 360, 300
        d.rectangle((x, y, x + w, y + h), outline=BLACK, width=2)
        d.rectangle((x, y, x + w, y + 48), fill=LIGHT, outline=BLACK, width=2)
        text_center(d, (x, y, x + w, y + 48), name, F_H)
        fy = y + 68
        for field in fields:
            d.text((x + 22, fy), field, font=F, fill=BLACK)
            fy += 34
        rects[name] = (x, y, x + w, y + h)
    arrow(d, (440, 710), (560, 710))
    d.text((466, 675), "teacher", font=F_SMALL, fill=BLACK)
    arrow(d, (440, 250), (560, 250))
    d.text((466, 215), "teacher", font=F_SMALL, fill=BLACK)
    arrow(d, (920, 720), (1120, 720))
    d.text((970, 685), "1:N", font=F_SMALL, fill=BLACK)
    arrow(d, (1300, 580), (1300, 435))
    d.text((1320, 505), "author", font=F_SMALL, fill=BLACK)
    arrow(d, (1120, 790), (440, 790))
    d.text((745, 755), "student", font=F_SMALL, fill=BLACK)
    d.text((80, 1030), "База данных реализована в PostgreSQL и используется backend-сервисом через слой репозитория.", font=F_H, fill=BLACK)
    save(img, DIAGRAMS, "diagram_03_data_model.png")


def attendance_sequence():
    img = Image.new("RGB", (1700, 950), WHITE)
    d = ImageDraw.Draw(img)
    title(d, "Последовательность работы модуля посещаемости")
    participants = ["Преподаватель", "Мобильное приложение", "REST API", "База данных", "Студент"]
    xs = [130, 455, 775, 1095, 1415]
    for x, name in zip(xs, participants):
        box(d, (x, 135, x + 210, 190), name, F_SMALL, fill=LIGHT)
        d.line((x + 105, 190, x + 105, 820), fill=GRAY, width=2)
    steps = [
        (0, 1, 255, "выбор занятия"),
        (1, 2, 325, "создать сессию"),
        (2, 3, 395, "записать session"),
        (3, 2, 465, "sessionId"),
        (2, 1, 535, "данные сессии"),
        (0, 1, 605, "отметить студентов"),
        (1, 2, 675, "records"),
        (2, 3, 745, "сохранить отметки"),
        (1, 4, 815, "показать статус"),
    ]
    for a, b, y, label in steps:
        start = (xs[a] + 105, y)
        end = (xs[b] + 105, y)
        arrow(d, start, end, width=2)
        d.text((min(start[0], end[0]) + 20, y - 28), label, font=F_SMALL, fill=BLACK)
    save(img, DIAGRAMS, "diagram_04_attendance_sequence.png")


def backend_scheme():
    img = Image.new("RGB", (1600, 930), WHITE)
    d = ImageDraw.Draw(img)
    title(d, "Схема серверной части")
    blocks = [
        ("Android client", 110, 370),
        ("Ktor routing\n/api", 430, 370),
        ("JWT auth\nпроверка токена", 760, 210),
        ("Repository\nучебные операции", 760, 530),
        ("PostgreSQL\nготовая база данных", 1110, 370),
    ]
    for text, x, y in blocks:
        box(d, (x, y, x + 260, y + 130), text, F)
    arrow(d, (370, 435), (430, 435))
    arrow(d, (690, 435), (760, 275))
    arrow(d, (690, 435), (760, 595))
    arrow(d, (1020, 595), (1110, 435))
    arrow(d, (1370, 435), (1370, 680))
    d.text((1110, 700), "таблицы: users, schedules,\ngrades, news,\nattendance_sessions,\nattendance_records", font=F, fill=BLACK)
    d.text((120, 760), "Серверная часть уже работает с базой данных; дальнейшие доработки касаются расширения функций, а не создания БД с нуля.", font=F_H, fill=BLACK)
    save(img, DIAGRAMS, "diagram_05_backend_scheme.png")


def wireframe(name, title_text, sections):
    img = Image.new("RGB", (720, 1200), WHITE)
    d = ImageDraw.Draw(img)
    d.rectangle((190, 55, 530, 1125), outline=BLACK, width=4)
    d.rounded_rectangle((260, 78, 460, 102), radius=8, outline=BLACK, width=2)
    d.text((240, 130), title_text, font=F_H, fill=BLACK)
    y = 190
    for label, h in sections:
        d.rectangle((230, y, 490, y + h), outline=BLACK, width=2)
        d.text((250, y + 18), label, font=F, fill=BLACK)
        y += h + 28
    d.rectangle((230, 1010, 490, 1070), outline=BLACK, width=2)
    for x in [275, 360, 445]:
        d.ellipse((x - 13, 1030, x + 13, 1056), outline=BLACK, width=2)
    d.text((225, 1140), "Черно-белый макет экрана в разработке", font=F_SMALL, fill=GRAY)
    save(img, WIREFRAMES, name)


def wireframes():
    wireframe("screen_01_role_selection.png", "Выбор роли", [("Логотип / название", 90), ("Кнопка: Студент", 95), ("Кнопка: Преподаватель", 95), ("Примечание", 90)])
    wireframe("screen_02_auth.png", "Вход в систему", [("Поле e-mail", 80), ("Поле пароль", 80), ("Кнопка входа", 80), ("Сообщение об ошибке", 80)])
    wireframe("screen_03_student_profile.png", "Профиль студента", [("Данные студента", 130), ("Сводка посещаемости", 150), ("Блок оценок", 170), ("QR-профиль", 120)])
    wireframe("screen_04_teacher_profile.png", "Профиль преподавателя", [("Данные преподавателя", 120), ("Закрепленные группы", 180), ("Список студентов", 210)])
    wireframe("screen_05_schedule.png", "Расписание", [("Фильтр группы", 80), ("Занятие 1", 120), ("Занятие 2", 120), ("Занятие 3", 120)])
    wireframe("screen_06_attendance_session.png", "Сессия посещаемости", [("Информация о занятии", 110), ("Студент / статус", 120), ("Студент / статус", 120), ("Кнопка закрытия", 80)])
    wireframe("screen_07_attendance_history.png", "История посещаемости", [("Общий процент", 130), ("Запись 1", 110), ("Запись 2", 110), ("Запись 3", 110)])
    wireframe("screen_08_news.png", "Новости", [("Новость 1", 140), ("Новость 2", 140), ("Новость 3", 140), ("Кнопка добавления", 80)])


def main():
    use_cases()
    architecture()
    database()
    attendance_sequence()
    backend_scheme()
    wireframes()
    print(OUT)


if __name__ == "__main__":
    main()
