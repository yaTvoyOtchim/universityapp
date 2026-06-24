from pathlib import Path
import shutil


ROOT = Path(r"C:\Users\sigma52\AndroidStudioProjects\universityapp")
WORK = ROOT / "outputs" / "manual-diploma-premium" / "presentations" / "defense"
SLIDES = WORK / "slides"
PREVIEW = WORK / "preview"
LAYOUT = WORK / "layout"
ASSETS = WORK / "assets"
SRC = ROOT / "outputs" / "app_screens"
OUT = Path(r"C:\Users\sigma52\Desktop\VKR_Yakimenko\Презентация_к_диплому_Якименко_стильная.pptx")


def js(s: str) -> str:
    return '"' + s.replace("\\", "/").replace('"', '\\"') + '"'


def prepare():
    if WORK.exists():
        shutil.rmtree(WORK)
    SLIDES.mkdir(parents=True)
    ASSETS.mkdir(parents=True)
    mapping = {
        "role": "01_role_selection.png",
        "login": "02_student_login.png",
        "student": "03_student_profile.png",
        "studentDetails": "04_student_profile_details.png",
        "teacher": "09_teacher_profile.png",
        "teacherAnalytics": "10_teacher_profile_analytics.png",
        "schedule": "11_teacher_schedule.png",
        "attendance": "12_attendance_session.png",
        "news": "13_news.png",
    }
    for key, filename in mapping.items():
        shutil.copy2(SRC / filename, ASSETS / f"{key}.png")
    return {key: (ASSETS / f"{key}.png").as_posix() for key in mapping}


def write_files(img):
    theme = f'''
export const C = {{
  ink: "#EAF2FF",
  muted: "#9FB3D1",
  dim: "#6D7F9A",
  bg: "#07111F",
  bg2: "#0C1B2F",
  panel: "#10233B",
  panel2: "#132A46",
  line: "#28445F",
  blue: "#4C8DFF",
  cyan: "#48D9F3",
  green: "#49D384",
  amber: "#FFB84D",
  red: "#FF5A6B",
  white: "#FFFFFF",
}};

export const IMG = {{
  role: {js(img["role"])},
  login: {js(img["login"])},
  student: {js(img["student"])},
  studentDetails: {js(img["studentDetails"])},
  teacher: {js(img["teacher"])},
  teacherAnalytics: {js(img["teacherAnalytics"])},
  schedule: {js(img["schedule"])},
  attendance: {js(img["attendance"])},
  news: {js(img["news"])},
}};

export function bg(slide, ctx) {{
  ctx.addShape(slide, {{ x: 0, y: 0, w: ctx.W, h: ctx.H, fill: C.bg }});
  ctx.addShape(slide, {{ x: 0, y: 0, w: ctx.W, h: 720, fill: C.bg2, line: {{ fill: "#00000000", width: 0 }} }});
  ctx.addShape(slide, {{ x: 64, y: 640, w: 1070, h: 1, fill: C.line }});
}}

export function base(slide, ctx, kicker, title, page) {{
  bg(slide, ctx);
  ctx.addText(slide, {{ text: kicker, x: 64, y: 42, w: 360, h: 22, fontSize: 12, bold: true, color: C.cyan, valign: "mid", name: "kicker-label" }});
  ctx.addText(slide, {{ text: title, x: 64, y: 78, w: 790, h: 98, fontSize: 38, bold: true, color: C.ink, typeface: ctx.fonts.title }});
  ctx.addText(slide, {{ text: "ВКР | цифровая автоматизированная система университета", x: 64, y: 660, w: 640, h: 22, fontSize: 11, color: C.dim }});
  ctx.addText(slide, {{ text: String(page).padStart(2, "0"), x: 1130, y: 654, w: 70, h: 24, fontSize: 14, bold: true, color: C.cyan, align: "right" }});
}}

export function panel(slide, ctx, x, y, w, h, fill = C.panel) {{
  return ctx.addShape(slide, {{ x, y, w, h, fill, line: {{ fill: C.line, width: 1 }} }});
}}

export function label(slide, ctx, text, x, y, w, h, color = C.muted) {{
  return ctx.addText(slide, {{ text, x, y, w, h, fontSize: 15, color, valign: "top" }});
}}

export function bullet(slide, ctx, text, x, y, w, color = C.ink) {{
  ctx.addShape(slide, {{ x, y: y + 8, w: 8, h: 8, geometry: "ellipse", fill: C.cyan }});
  return ctx.addText(slide, {{ text, x: x + 24, y, w, h: 58, fontSize: 19, color, valign: "top" }});
}}

export function stat(slide, ctx, value, labelText, x, y, w, accent = C.blue) {{
  panel(slide, ctx, x, y, w, 96, "#0D2139");
  ctx.addText(slide, {{ text: value, x: x + 18, y: y + 14, w: w - 36, h: 36, fontSize: 30, bold: true, color: accent, typeface: ctx.fonts.title }});
  ctx.addText(slide, {{ text: labelText, x: x + 18, y: y + 54, w: w - 36, h: 30, fontSize: 14, color: C.muted }});
}}

export async function phone(slide, ctx, path, x, y, h, name = "") {{
  const w = h * 0.45;
  ctx.addShape(slide, {{ x: x - 10, y: y - 10, w: w + 20, h: h + 20, fill: "#07111F", line: {{ fill: "#32506F", width: 2 }} }});
  ctx.addShape(slide, {{ x: x + w * 0.34, y: y - 2, w: w * 0.32, h: 5, fill: "#5F7896" }});
  await ctx.addImage(slide, {{ path, x, y, w, h, fit: "cover", alt: name }});
  return {{ x, y, w, h }};
}}

export function step(slide, ctx, n, title, text, x, y, w) {{
  ctx.addShape(slide, {{ x, y, w: 42, h: 42, geometry: "ellipse", fill: C.blue }});
  ctx.addText(slide, {{ text: String(n), x, y: y + 7, w: 42, h: 24, fontSize: 16, bold: true, color: C.white, align: "center", valign: "mid" }});
  ctx.addText(slide, {{ text: title, x: x + 58, y: y - 2, w, h: 26, fontSize: 21, bold: true, color: C.ink }});
  ctx.addText(slide, {{ text, x: x + 58, y: y + 30, w, h: 46, fontSize: 15, color: C.muted }});
}}
'''.strip()
    (SLIDES / "theme.mjs").write_text(theme, encoding="utf-8")

    slides = {
        "slide-01.mjs": '''
import { C, IMG, bg, phone, stat } from "./theme.mjs";
export async function slide01(presentation, ctx) {
  const slide = presentation.slides.add();
  bg(slide, ctx);
  ctx.addText(slide, { text: "DIPLOMA DEFENSE", x: 68, y: 48, w: 240, h: 24, fontSize: 12, bold: true, color: C.cyan });
  ctx.addText(slide, { text: "Цифровая автоматизированная система университета", x: 68, y: 108, w: 610, h: 166, fontSize: 50, bold: true, color: C.ink, typeface: ctx.fonts.title });
  ctx.addText(slide, { text: "Мобильный прототип для ролей студента и преподавателя: расписание, новости, QR-профиль, посещаемость и аналитика.", x: 72, y: 302, w: 540, h: 72, fontSize: 20, color: C.muted });
  stat(slide, ctx, "12", "слайдов для защиты", 72, 442, 180, C.cyan);
  stat(slide, ctx, "9", "актуальных экранов из приложения", 276, 442, 240, C.green);
  ctx.addText(slide, { text: "Якименко Никита Дмитриевич · 09.04.01", x: 72, y: 586, w: 500, h: 24, fontSize: 17, color: C.ink });
  await phone(slide, ctx, IMG.role, 716, 76, 540, "Выбор роли");
  await phone(slide, ctx, IMG.attendance, 950, 118, 500, "Отметка посещаемости");
  return slide;
}
''',
        "slide-02.mjs": '''
import { C, IMG, base, bullet, panel, phone } from "./theme.mjs";
export async function slide02(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "АКТУАЛЬНОСТЬ", "Университетскому процессу нужен единый мобильный контур", 2);
  panel(slide, ctx, 72, 198, 520, 342);
  bullet(slide, ctx, "Учебные данные живут в разных сценариях: расписание, оценки, новости, посещаемость.", 112, 236, 430);
  bullet(slide, ctx, "Ручной контроль присутствия плохо масштабируется и слабо прозрачен для студентов.", 112, 334, 430);
  bullet(slide, ctx, "Роли требуют разного интерфейса и разных прав доступа.", 112, 432, 430);
  await phone(slide, ctx, IMG.role, 752, 164, 430, "Выбор роли");
  ctx.addText(slide, { text: "Первый экран сразу разделяет сценарии студента и преподавателя.", x: 728, y: 612, w: 360, h: 34, fontSize: 16, color: C.muted });
  return slide;
}
''',
        "slide-03.mjs": '''
import { C, IMG, base, step, phone } from "./theme.mjs";
export async function slide03(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "ЦЕЛЬ И ЗАДАЧИ", "Цель — разработать рабочий прототип цифровой системы университета", 3);
  step(slide, ctx, 1, "Анализ", "предметная область, существующие решения и требования", 82, 200, 500);
  step(slide, ctx, 2, "Проектирование", "роли, архитектура, модель данных и модуль посещаемости", 82, 300, 500);
  step(slide, ctx, 3, "Реализация", "Android-приложение, локальные данные и подготовка REST-контуров", 82, 400, 500);
  step(slide, ctx, 4, "Проверка", "unit-тесты, сборка debug-версии и оценка результата", 82, 500, 500);
  await phone(slide, ctx, IMG.login, 842, 154, 440, "Вход в систему");
  return slide;
}
''',
        "slide-04.mjs": '''
import { C, IMG, base, panel, phone } from "./theme.mjs";
export async function slide04(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "РОЛЕВАЯ МОДЕЛЬ", "Доступ разделён по ролям, а сценарии не смешиваются", 4);
  const rows = [
    ["Студент", "Профиль, оценки, расписание, новости, QR и история посещаемости", C.blue],
    ["Преподаватель", "Группы, студенты, расписание, отметка присутствия и аналитика", C.green],
    ["Редактор новостей", "Управление информационной лентой без доступа к учебным данным", C.amber],
  ];
  rows.forEach((r, i) => {
    const y = 198 + i * 116;
    panel(slide, ctx, 80, y, 610, 82, "#0D2139");
    ctx.addShape(slide, { x: 106, y: y + 24, w: 34, h: 34, geometry: "ellipse", fill: r[2] });
    ctx.addText(slide, { text: r[0], x: 160, y: y + 14, w: 210, h: 28, fontSize: 23, bold: true, color: C.ink });
    ctx.addText(slide, { text: r[1], x: 160, y: y + 46, w: 480, h: 24, fontSize: 15, color: C.muted });
  });
  await phone(slide, ctx, IMG.role, 832, 178, 410, "Ролевая модель");
  return slide;
}
''',
        "slide-05.mjs": '''
import { C, IMG, base, panel, phone } from "./theme.mjs";
export async function slide05(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "ПРОДУКТОВЫЙ МАРШРУТ", "Пользователь проходит короткий путь от роли до рабочего сценария", 5);
  const items = [["Роль", 86], ["Вход", 270], ["Кабинет", 454], ["Модуль", 638], ["Результат", 822]];
  items.forEach((it, i) => {
    panel(slide, ctx, it[1], 210, 126, 74, i === 4 ? "#123B33" : "#0D2139");
    ctx.addText(slide, { text: it[0], x: it[1], y: 232, w: 126, h: 24, fontSize: 20, bold: true, color: i === 4 ? C.green : C.ink, align: "center" });
    if (i < items.length - 1) ctx.addShape(slide, { x: it[1] + 138, y: 246, w: 32, h: 2, fill: C.cyan });
  });
  ctx.addText(slide, { text: "Сценарии собраны в три основных вкладки: профиль, расписание и новости. Для преподавателя расписание расширяется действием «Посещаемость».", x: 92, y: 330, w: 500, h: 78, fontSize: 20, color: C.muted });
  await phone(slide, ctx, IMG.student, 690, 338, 270, "Профиль студента");
  await phone(slide, ctx, IMG.schedule, 840, 338, 270, "Расписание");
  await phone(slide, ctx, IMG.news, 990, 338, 270, "Новости");
  return slide;
}
''',
        "slide-06.mjs": '''
import { C, IMG, base, panel, label } from "./theme.mjs";
export async function slide06(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "АРХИТЕКТУРА", "Слои приложения позволяют заменить локальные данные серверным контуром", 6);
  const layers = [
    ["Fragment / UI", "экраны и пользовательские действия"],
    ["ViewModel", "состояние экранов и асинхронная логика"],
    ["Repository", "единый интерфейс доступа к данным"],
    ["DataSource", "локальная демо-база или REST API"],
  ];
  layers.forEach((l, i) => {
    const y = 198 + i * 86;
    panel(slide, ctx, 90, y, 500, 58, i === 0 ? "#11345A" : "#0D2139");
    ctx.addText(slide, { text: l[0], x: 118, y: y + 12, w: 180, h: 24, fontSize: 21, bold: true, color: C.ink });
    label(slide, ctx, l[1], 310, y + 16, 250, 24);
    if (i < layers.length - 1) ctx.addShape(slide, { x: 333, y: y + 64, w: 2, h: 22, fill: C.cyan });
  });
  panel(slide, ctx, 690, 204, 380, 270, "#0D2139");
  ctx.addText(slide, { text: "Backend-ready", x: 730, y: 244, w: 280, h: 40, fontSize: 34, bold: true, color: C.cyan, typeface: ctx.fonts.title });
  ctx.addText(slide, { text: "DTO-модели, Retrofit, Ktor и PostgreSQL описывают путь перехода от демонстрационной реализации к серверной версии.", x: 730, y: 314, w: 290, h: 108, fontSize: 20, color: C.muted });
  return slide;
}
''',
        "slide-07.mjs": '''
import { C, IMG, base, stat, phone } from "./theme.mjs";
export async function slide07(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "КАБИНЕТ СТУДЕНТА", "Студент видит идентификацию, QR-профиль, посещаемость и оценки", 7);
  await phone(slide, ctx, IMG.student, 92, 164, 450, "Профиль студента");
  await phone(slide, ctx, IMG.studentDetails, 358, 164, 450, "Посещаемость и оценки");
  stat(slide, ctx, "QR", "быстрая идентификация профиля", 720, 194, 300, C.cyan);
  stat(slide, ctx, "50%", "пример текущей посещаемости", 720, 320, 300, C.red);
  stat(slide, ctx, "3 оценки", "краткая успеваемость по предметам", 720, 446, 300, C.green);
  return slide;
}
''',
        "slide-08.mjs": '''
import { C, IMG, base, phone, bullet } from "./theme.mjs";
export async function slide08(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "КАБИНЕТ ПРЕПОДАВАТЕЛЯ", "Преподаватель управляет группами и видит посещаемость в зоне риска", 8);
  await phone(slide, ctx, IMG.teacher, 94, 166, 430, "Профиль преподавателя");
  await phone(slide, ctx, IMG.teacherAnalytics, 374, 166, 430, "Аналитика преподавателя");
  bullet(slide, ctx, "Выбор закреплённой группы CS-101 / CS-102.", 720, 214, 360);
  bullet(slide, ctx, "Сводка по средней посещаемости и студентам в зоне риска.", 720, 318, 360);
  bullet(slide, ctx, "Быстрый переход к студентам и просмотру успеваемости.", 720, 422, 360);
  return slide;
}
''',
        "slide-09.mjs": '''
import { C, IMG, base, phone, step } from "./theme.mjs";
export async function slide09(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "ПОСЕЩАЕМОСТЬ", "Отметка занятия превращает расписание в инструмент контроля группы", 9);
  await phone(slide, ctx, IMG.schedule, 86, 166, 430, "Расписание преподавателя");
  await phone(slide, ctx, IMG.attendance, 370, 166, 430, "Отметка посещаемости");
  step(slide, ctx, 1, "Выбор занятия", "кнопка «Посещаемость» открывает сессию", 700, 220, 360);
  step(slide, ctx, 2, "Фиксация статуса", "преподаватель отмечает каждого студента", 700, 330, 360);
  step(slide, ctx, 3, "Сводка риска", "система показывает среднюю посещаемость и зоны риска", 700, 440, 360);
  return slide;
}
''',
        "slide-10.mjs": '''
import { C, IMG, base, phone, panel } from "./theme.mjs";
export async function slide10(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "ИНФОРМИРОВАНИЕ", "Лента кампуса закрывает сценарий оперативных объявлений", 10);
  await phone(slide, ctx, IMG.news, 122, 154, 470, "Новости кампуса");
  panel(slide, ctx, 580, 210, 470, 82, "#0D2139");
  ctx.addText(slide, { text: "Единый канал", x: 610, y: 228, w: 260, h: 26, fontSize: 24, bold: true, color: C.ink });
  ctx.addText(slide, { text: "объявления, события и важные обновления университета", x: 610, y: 260, w: 390, h: 22, fontSize: 15, color: C.muted });
  panel(slide, ctx, 580, 330, 470, 82, "#0D2139");
  ctx.addText(slide, { text: "Редактор новостей", x: 610, y: 348, w: 300, h: 26, fontSize: 24, bold: true, color: C.cyan });
  ctx.addText(slide, { text: "отдельное право управления контентом без доступа к учебным данным", x: 610, y: 380, w: 390, h: 22, fontSize: 15, color: C.muted });
  panel(slide, ctx, 580, 450, 470, 82, "#0D2139");
  ctx.addText(slide, { text: "Мобильный формат", x: 610, y: 468, w: 300, h: 26, fontSize: 24, bold: true, color: C.green });
  ctx.addText(slide, { text: "новости доступны рядом с расписанием и профилем", x: 610, y: 500, w: 390, h: 22, fontSize: 15, color: C.muted });
  return slide;
}
''',
        "slide-11.mjs": '''
import { C, base, panel, stat } from "./theme.mjs";
export async function slide11(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "КАЧЕСТВО И ВНЕДРЕНИЕ", "Прототип готов к расширению без смены пользовательской логики", 11);
  stat(slide, ctx, "JUnit", "unit-тесты бизнес-логики и QR-данных", 90, 210, 260, C.green);
  stat(slide, ctx, "Gradle", "проверка debug-сборки и ресурсов", 382, 210, 260, C.cyan);
  stat(slide, ctx, "REST", "подготовленные DTO и API-контракты", 674, 210, 260, C.blue);
  const y = 400;
  ["Android client", "Ktor backend", "PostgreSQL"].forEach((t, i) => {
    const x = 140 + i * 300;
    panel(slide, ctx, x, y, 220, 82, "#0D2139");
    ctx.addText(slide, { text: t, x, y: y + 26, w: 220, h: 24, fontSize: 22, bold: true, color: C.ink, align: "center" });
    if (i < 2) ctx.addShape(slide, { x: x + 238, y: y + 40, w: 44, h: 2, fill: C.cyan });
  });
  ctx.addText(slide, { text: "Архитектура допускает переход от локальной демонстрации к серверной версии с постоянным хранилищем.", x: 148, y: 530, w: 780, h: 48, fontSize: 22, color: C.muted, align: "center" });
  return slide;
}
''',
        "slide-12.mjs": '''
import { C, IMG, base, phone, stat } from "./theme.mjs";
export async function slide12(presentation, ctx) {
  const slide = presentation.slides.add();
  base(slide, ctx, "ИТОГ РАБОТЫ", "Получен демонстрационный прототип, который показывает полный учебный цикл", 12);
  stat(slide, ctx, "Снижение ручных операций", "посещаемость и учебные данные в одном приложении", 82, 202, 320, C.cyan);
  stat(slide, ctx, "Прозрачность контроля", "студент и преподаватель видят разные, но согласованные данные", 430, 202, 350, C.green);
  stat(slide, ctx, "Готовность к развитию", "backend, база данных и REST-контуры описаны для следующего этапа", 808, 202, 330, C.blue);
  await phone(slide, ctx, IMG.role, 110, 382, 210, "Роли");
  await phone(slide, ctx, IMG.studentDetails, 340, 382, 210, "Студент");
  await phone(slide, ctx, IMG.teacherAnalytics, 570, 382, 210, "Преподаватель");
  await phone(slide, ctx, IMG.attendance, 800, 382, 210, "Посещаемость");
  await phone(slide, ctx, IMG.news, 1030, 382, 210, "Новости");
  return slide;
}
''',
    }
    for name, body in slides.items():
        (SLIDES / name).write_text(body.strip() + "\n", encoding="utf-8")


if __name__ == "__main__":
    img = prepare()
    write_files(img)
    print(WORK)
