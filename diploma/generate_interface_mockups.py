from pathlib import Path
from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "interface"
OUT.mkdir(exist_ok=True)


BG = "#EDF4FF"
CARD = "#FCFEFF"
MUTED = "#F3F8FF"
TEXT = "#0F1F3A"
SUB = "#5E7190"
BLUE = "#2F7BFF"
BLUE_SOFT = "#DCEBFF"
GREEN = "#16A34A"
RED = "#DC2626"
OUTLINE = "#C8D9F0"
DIVIDER = "#E4ECF9"


def font(size=24, bold=False):
    candidates = [
        "C:/Windows/Fonts/arialbd.ttf" if bold else "C:/Windows/Fonts/arial.ttf",
        "C:/Windows/Fonts/timesbd.ttf" if bold else "C:/Windows/Fonts/times.ttf",
    ]
    for path in candidates:
        if Path(path).exists():
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


F_TITLE = font(34, True)
F_H = font(26, True)
F = font(22)
F_SMALL = font(18)
F_TINY = font(15)


def wrap(draw, text, max_width, fnt):
    words = text.split()
    lines = []
    current = ""
    for word in words:
        candidate = word if not current else current + " " + word
        if draw.textbbox((0, 0), candidate, font=fnt)[2] <= max_width:
            current = candidate
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines


def text(draw, xy, value, fnt=F, fill=TEXT, max_width=None, line_gap=4):
    x, y = xy
    if max_width:
        for line in wrap(draw, value, max_width, fnt):
            draw.text((x, y), line, font=fnt, fill=fill)
            y += fnt.size + line_gap
        return y
    draw.text((x, y), value, font=fnt, fill=fill)
    return y + fnt.size + line_gap


def card(draw, box, radius=26, fill=CARD, outline=OUTLINE):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=2)


def pill(draw, box, value, fill=BLUE_SOFT, outline=OUTLINE, color=BLUE, fnt=F_SMALL):
    draw.rounded_rectangle(box, radius=18, fill=fill, outline=outline, width=1)
    bbox = draw.textbbox((0, 0), value, font=fnt)
    x = box[0] + (box[2] - box[0] - (bbox[2] - bbox[0])) / 2
    y = box[1] + (box[3] - box[1] - (bbox[3] - bbox[1])) / 2 - 1
    draw.text((x, y), value, font=fnt, fill=color)


def phone(title_value, active_tab=None):
    img = Image.new("RGB", (480, 980), "#D8E7FA")
    d = ImageDraw.Draw(img)
    d.rounded_rectangle((24, 20, 456, 960), radius=42, fill=BG, outline="#9FB5D5", width=3)
    d.rounded_rectangle((190, 35, 290, 47), radius=8, fill="#95A7C2")
    text(d, (52, 76), title_value, F_TITLE, TEXT, max_width=370)
    return img, d


def bottom_nav(draw, active):
    y = 875
    card(draw, (64, y, 416, y + 58), radius=24, fill=CARD)
    items = [("Профиль", 102), ("Расписание", 218), ("Новости", 338)]
    for name, x in items:
        color = BLUE if name == active else SUB
        draw.ellipse((x - 12, y + 13, x + 12, y + 37), fill=color)
        text(draw, (x - 34, y + 39), name, F_TINY, color)


def save(img, name):
    path = OUT / name
    img.save(path, quality=95)
    print(path)
    return path


def role_screen():
    img, d = phone("Digital Campus")
    text(d, (52, 160), "Кто вы сегодня?", F_H, TEXT)
    text(d, (52, 198), "Выберите роль и войдите под учетной записью.", F, SUB, max_width=370)
    card(d, (52, 290, 428, 420))
    pill(d, (78, 322, 146, 370), "С", fill=BLUE, outline=BLUE, color="#FFFFFF", fnt=F_H)
    text(d, (170, 314), "Студент", F_H, TEXT)
    text(d, (170, 352), "Профиль, оценки, расписание и новости.", F_SMALL, SUB, max_width=220)
    card(d, (52, 456, 428, 586))
    pill(d, (78, 488, 146, 536), "П", fill=GREEN, outline=GREEN, color="#FFFFFF", fnt=F_H)
    text(d, (170, 480), "Преподаватель", F_H, TEXT)
    text(d, (170, 518), "Группы, студенты и посещаемость.", F_SMALL, SUB, max_width=220)
    return save(img, "screen_01_role_selection.png")


def auth_screen():
    img, d = phone("Вход в систему")
    text(d, (52, 154), "Личный кабинет университета", F_SMALL, BLUE)
    text(d, (52, 190), "Введите email и пароль.", F, SUB)
    card(d, (52, 270, 428, 630))
    text(d, (80, 305), "Email", F_SMALL, SUB)
    card(d, (80, 335, 400, 392), radius=18, fill="#FFFFFF")
    text(d, (100, 350), "student@univ.edu", F_SMALL, TEXT)
    text(d, (80, 420), "Пароль", F_SMALL, SUB)
    card(d, (80, 450, 400, 507), radius=18, fill="#FFFFFF")
    text(d, (100, 465), "••••••••", F_SMALL, TEXT)
    d.rounded_rectangle((80, 545, 400, 604), radius=20, fill=BLUE)
    text(d, (210, 562), "Войти", F, "#FFFFFF")
    return save(img, "screen_02_auth.png")


def student_profile():
    img, d = phone("Профиль")
    card(d, (52, 140, 428, 245))
    d.ellipse((78, 168, 138, 228), fill=BLUE)
    text(d, (158, 166), "Алиса Иванова", F_H, TEXT)
    text(d, (158, 202), "Группа: CS-101", F_SMALL, SUB)

    card(d, (52, 270, 428, 515))
    text(d, (78, 292), "Посещаемость", F_H, TEXT)
    text(d, (78, 340), "75% посещаемости", font(32, True), TEXT)
    d.rounded_rectangle((78, 390, 402, 406), radius=8, fill=BLUE_SOFT)
    d.rounded_rectangle((78, 390, 321, 406), radius=8, fill=BLUE)
    pill(d, (78, 430, 268, 472), "Есть риск", color=BLUE)
    text(d, (78, 484), "Всего занятий: 2 • Пропуски: 0 • Опоздания: 1", F_TINY, SUB, max_width=320)

    card(d, (52, 540, 428, 790))
    text(d, (78, 562), "Успеваемость", F_H, TEXT)
    rows = [("Математика", "5"), ("Программирование", "4"), ("Физика", "5")]
    y = 612
    for subject, score in rows:
        card(d, (78, y, 402, y + 48), radius=16, fill=MUTED, outline=DIVIDER)
        text(d, (96, y + 12), subject, F_SMALL, TEXT)
        pill(d, (340, y + 8, 386, y + 40), score, fill=BLUE_SOFT, color=BLUE, fnt=F_SMALL)
        y += 58
    bottom_nav(d, "Профиль")
    return save(img, "screen_03_student_profile.png")


def teacher_profile():
    img, d = phone("Профиль")
    card(d, (52, 130, 428, 230))
    d.ellipse((78, 158, 138, 218), fill=GREEN)
    text(d, (158, 150), "Петров Б. А.", F_H, TEXT)
    text(d, (158, 188), "Группы: CS-101, CS-102", F_SMALL, SUB)

    card(d, (52, 255, 428, 475))
    text(d, (78, 278), "Аналитика посещаемости", F_H, TEXT)
    pill(d, (78, 330, 402, 374), "CS-101: средняя 62%, риск 2 из 2", color=BLUE)
    text(d, (78, 405), "В зоне риска", F, TEXT)
    text(d, (78, 438), "Алиса Иванова - 50%\nПетр Сидоров - 75%", F_SMALL, SUB)

    card(d, (52, 500, 428, 800))
    text(d, (78, 522), "Студенты группы", F_H, TEXT)
    rows = [("Алиса Иванова", "50%", RED, "Высокий риск"), ("Петр Сидоров", "75%", BLUE, "Есть риск")]
    y = 575
    for name, percent, color, risk in rows:
        card(d, (78, y, 402, y + 88), radius=16, fill=MUTED, outline=DIVIDER)
        text(d, (96, y + 12), name, F_SMALL, TEXT)
        text(d, (96, y + 42), f"Посещаемость: {percent}", F_TINY, SUB)
        pill(d, (252, y + 38, 386, y + 72), risk, color=color, fnt=F_TINY)
        y += 100
    bottom_nav(d, "Профиль")
    return save(img, "screen_04_teacher_profile.png")


def schedule_screen():
    img, d = phone("Расписание")
    text(d, (52, 142), "Группа преподавателя", F_SMALL, SUB)
    pill(d, (52, 172, 180, 214), "CS-101", color=BLUE)
    items = [
        ("Математика", "09:00-10:30", "101"),
        ("Физика", "10:40-12:10", "202"),
        ("Программирование", "13:00-14:30", "303"),
    ]
    y = 245
    for subject, time_value, room in items:
        card(d, (52, y, 428, y + 150))
        text(d, (78, y + 18), subject, F_H, TEXT)
        pill(d, (78, y + 58, 220, y + 95), time_value, color=BLUE)
        text(d, (78, y + 105), f"Преподаватель: Петров Б. А. • ауд. {room}", F_TINY, SUB, max_width=300)
        text(d, (78, y + 128), "Посещаемость", F_SMALL, BLUE)
        y += 170
    bottom_nav(d, "Расписание")
    return save(img, "screen_05_schedule.png")


def attendance_session():
    img, d = phone("Отметка посещаемости")
    card(d, (52, 135, 428, 355))
    text(d, (78, 158), "Математика", F_H, TEXT)
    text(d, (78, 194), "CS-101 • 2026-04-28", F_SMALL, SUB)
    pill(d, (78, 228, 220, 268), "Сессия открыта", color=GREEN)
    text(d, (78, 292), "Отмечено: 1 из 2", F_SMALL, SUB)
    text(d, (78, 322), "Средняя посещаемость группы: 62%", F_TINY, SUB)

    card(d, (52, 380, 428, 820))
    text(d, (78, 405), "Студенты группы", F_H, TEXT)
    rows = [("Алиса Иванова", "Не отмечен", RED, "50%"), ("Петр Сидоров", "Присутствовал", GREEN, "75%")]
    y = 462
    for name, status, color, percent in rows:
        card(d, (78, y, 402, y + 132), radius=18, fill=MUTED, outline=DIVIDER)
        text(d, (96, y + 13), name, F_SMALL, TEXT)
        pill(d, (96, y + 46, 235, y + 82), status, color=color, fnt=F_TINY)
        text(d, (96, y + 94), f"Посещаемость: {percent}", F_TINY, SUB)
        y += 148
    return save(img, "screen_06_attendance_session.png")


def attendance_history():
    img, d = phone("История посещаемости")
    card(d, (52, 135, 428, 335))
    text(d, (78, 158), "Посещаемость", F_H, TEXT)
    text(d, (78, 205), "50% посещаемости", font(32, True), TEXT)
    pill(d, (78, 260, 265, 302), "Высокий риск", color=RED)

    card(d, (52, 360, 428, 810))
    text(d, (78, 385), "Все занятия", F_H, TEXT)
    rows = [("Программирование", "2026-04-03", "Отсутствовал", RED), ("Математика", "2026-04-01", "Присутствовал", GREEN)]
    y = 440
    for subject, date, status, color in rows:
        card(d, (78, y, 402, y + 100), radius=16, fill=MUTED, outline=DIVIDER)
        text(d, (96, y + 14), subject, F_SMALL, TEXT)
        text(d, (96, y + 44), f"Дата: {date}", F_TINY, SUB)
        pill(d, (250, y + 44, 386, y + 78), status, color=color, fnt=F_TINY)
        y += 116
    return save(img, "screen_07_attendance_history.png")


def news_screen():
    img, d = phone("Новости")
    text(d, (52, 142), "Лента кампуса", F_SMALL, BLUE)
    rows = [
        ("Начало семестра", "Проверьте расписание и список дисциплин."),
        ("Научная конференция", "Регистрация открыта до конца месяца."),
        ("Олимпиада по программированию", "Команды могут подать заявку онлайн."),
    ]
    y = 205
    for title, body in rows:
        card(d, (52, y, 428, y + 145))
        text(d, (78, y + 18), title, F_H, TEXT, max_width=320)
        text(d, (78, y + 62), body, F_SMALL, SUB, max_width=310)
        text(d, (78, y + 108), "Обновлено", F_TINY, BLUE)
        y += 165
    bottom_nav(d, "Новости")
    return save(img, "screen_08_news.png")


def main():
    role_screen()
    auth_screen()
    student_profile()
    teacher_profile()
    schedule_screen()
    attendance_session()
    attendance_history()
    news_screen()


if __name__ == "__main__":
    main()
