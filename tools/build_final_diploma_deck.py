from __future__ import annotations

import json
import shutil
from pathlib import Path


ROOT = Path(r"C:\Users\sigma52\AndroidStudioProjects\universityapp")
SCREEN_DIR = ROOT / "outputs" / "presentation_actual_screens"
WORKSPACE = ROOT / "outputs" / "manual-diploma-final" / "presentations" / "diploma-defense"
SLIDES = WORKSPACE / "slides"
ASSETS = WORKSPACE / "assets"
QA = WORKSPACE / "qa"
OUTPUT = Path(r"C:\Users\sigma52\Desktop\VKR_Yakimenko\Презентация_к_диплому_Якименко_финальная.pptx")


def js(value: str) -> str:
    return json.dumps(value, ensure_ascii=False)


def copy_assets() -> dict[str, str]:
    ASSETS.mkdir(parents=True, exist_ok=True)
    mapping = {
        "role": "01_role_after_wait.png",
        "auth": "02_auth_student.png",
        "student_profile": "03_student_profile_current.png",
        "student_schedule": "04_student_schedule_current.png",
        "student_news": "05_student_news_current.png",
        "teacher_auth": "06_auth_teacher.png",
        "teacher_profile": "07_teacher_profile_current.png",
        "teacher_schedule": "08_teacher_schedule_current.png",
        "attendance": "09_attendance_session_current.png",
        "attendance_marked": "10_attendance_marked_current.png",
        "attendance_students": "11_attendance_students_current.png",
    }
    result = {}
    for key, filename in mapping.items():
        source = SCREEN_DIR / filename
        if not source.exists():
            raise FileNotFoundError(source)
        target = ASSETS / filename
        shutil.copy2(source, target)
        result[key] = target.as_posix()
    return result


def write_text_files() -> None:
    QA.mkdir(parents=True, exist_ok=True)
    (WORKSPACE / "profile-plan.txt").write_text(
        "\n".join(
            [
                "task mode: create",
                "primary deck-profile: engineering-platform",
                "source assets: actual emulator screenshots from current debug APK",
                "required proof objects: app screenshots, architecture diagram, data model, attendance workflow, test/deployment summary",
                "known missing inputs: none",
            ]
        ),
        encoding="utf-8",
    )
    (WORKSPACE / "claim-spine.txt").write_text(
        "\n".join(
            [
                "thesis: Разработан актуальный прототип цифровой автоматизированной системы университета с мобильным клиентом, ролями, расписанием, новостями и учетом посещаемости.",
                "audience: комиссия по защите ВКР",
                "arc: проблема -> цель -> проектирование -> реализация -> проверка -> эффект",
                "slides: 15",
            ]
        ),
        encoding="utf-8",
    )
    (WORKSPACE / "design-system.txt").write_text(
        "\n".join(
            [
                "slide size: 1280x720",
                "visual style: deep navy, electric blue, mint accents, glass panels, real mobile screenshots",
                "typography: Aptos Display / Aptos",
                "asset policy: screenshots captured from current app build on Android emulator; no external screenshots",
            ]
        ),
        encoding="utf-8",
    )
    (QA / "comeback-scorecard.txt").write_text(
        "initial score target: >= 40/45; inspect contact sheet and full-size high-risk slides before delivery\n",
        encoding="utf-8",
    )


def write_theme() -> None:
    theme = r'''
export const C = {
  ink: "#EAF2FF",
  paper: "#F7FAFF",
  navy: "#071A33",
  navy2: "#0C2B52",
  blue: "#2F80FF",
  cyan: "#58D7FF",
  mint: "#66E3B4",
  violet: "#B79CFF",
  amber: "#FFD166",
  danger: "#FF6B7A",
  muted: "#8DA4C4",
  line: "#27496F",
  white: "#FFFFFF",
  darkPanel: "#0F2747",
  panel: "#12345D",
};

export function bg(slide, ctx) {
  ctx.addShape(slide, { x: 0, y: 0, w: ctx.W, h: ctx.H, fill: C.navy });
  ctx.addShape(slide, { x: 0, y: 0, w: ctx.W, h: 720, fill: "#0A203D" });
  ctx.addShape(slide, { x: 0, y: 0, w: 16, h: ctx.H, fill: C.blue });
  ctx.addShape(slide, { x: 1028, y: -180, w: 360, h: 360, geometry: "ellipse", fill: "#123B6B", line: { fill: "#123B6B", width: 0 } });
  ctx.addShape(slide, { x: -120, y: 510, w: 300, h: 300, geometry: "ellipse", fill: "#0E415C", line: { fill: "#0E415C", width: 0 } });
}

export function header(slide, ctx, kicker, title, page) {
  bg(slide, ctx);
  ctx.addText(slide, { text: kicker, x: 62, y: 38, w: 340, h: 22, fontSize: 12, bold: true, color: C.cyan, name: "kicker-label" });
  ctx.addText(slide, { text: title, x: 62, y: 74, w: 780, h: 92, fontSize: 34, bold: true, color: C.ink, typeface: ctx.fonts.title });
  ctx.addShape(slide, { x: 62, y: 646, w: 1080, h: 1, fill: "#214264" });
  ctx.addText(slide, { text: "ВКР · цифровая автоматизированная система университета", x: 62, y: 666, w: 640, h: 22, fontSize: 11, color: C.muted });
  ctx.addText(slide, { text: String(page).padStart(2, "0"), x: 1134, y: 660, w: 60, h: 28, fontSize: 14, bold: true, color: C.cyan, align: "right" });
}

export function chip(slide, ctx, text, x, y, w, color = C.blue) {
  ctx.addShape(slide, { x, y, w, h: 36, fill: "#102B4C", line: { fill: color, width: 1 } });
  ctx.addText(slide, { text, x: x + 14, y: y + 7, w: w - 28, h: 22, fontSize: 14, bold: true, color });
}

export function panel(slide, ctx, x, y, w, h, fill = "#0F2747") {
  return ctx.addShape(slide, { x, y, w, h, fill, line: { fill: "#28537E", width: 1 } });
}

export function bullet(slide, ctx, text, x, y, w, accent = C.cyan) {
  ctx.addShape(slide, { x, y: y + 9, w: 8, h: 8, geometry: "ellipse", fill: accent, line: { fill: accent, width: 0 } });
  ctx.addText(slide, { text, x: x + 22, y, w, h: 54, fontSize: 18, color: C.ink });
}

export function metric(slide, ctx, value, label, x, y, w, color = C.cyan) {
  panel(slide, ctx, x, y, w, 92);
  ctx.addText(slide, { text: value, x: x + 18, y: y + 12, w: w - 36, h: 36, fontSize: 30, bold: true, color, typeface: ctx.fonts.title });
  ctx.addText(slide, { text: label, x: x + 18, y: y + 52, w: w - 36, h: 30, fontSize: 14, color: C.ink });
}

export async function phone(slide, ctx, path, x, y, w, h, alt = "") {
  ctx.addShape(slide, { x: x - 8, y: y - 8, w: w + 16, h: h + 16, fill: "#07101F", line: { fill: "#4B78B6", width: 1 } });
  ctx.addShape(slide, { x: x + w * 0.38, y: y - 1, w: w * 0.24, h: 8, fill: "#6B86A8", line: { fill: "#6B86A8", width: 0 } });
  return ctx.addImage(slide, { path, x, y, w, h, fit: "cover", alt });
}

export function arrow(slide, ctx, x1, y1, x2, y2, color = C.cyan) {
  ctx.addShape(slide, { x: x1, y: y1, w: x2 - x1, h: 2, fill: color, line: { fill: color, width: 0 } });
  ctx.addShape(slide, { x: x2 - 10, y: y2 - 6, w: 12, h: 12, geometry: "triangle", fill: color, line: { fill: color, width: 0 } });
}
'''.strip()
    (SLIDES / "theme.mjs").write_text(theme + "\n", encoding="utf-8")


def write_slides(img: dict[str, str]) -> None:
    slides: dict[str, str] = {}
    slides["slide-01.mjs"] = f'''
import {{ C, bg, phone, metric }} from "./theme.mjs";
export async function slide01(presentation, ctx) {{
  const slide = presentation.slides.add();
  bg(slide, ctx);
  ctx.addText(slide, {{ text: "ВЫПУСКНАЯ\\nКВАЛИФИКАЦИОННАЯ\\nРАБОТА", x: 62, y: 54, w: 360, h: 78, fontSize: 18, bold: true, color: C.cyan }});
  ctx.addText(slide, {{ text: "Разработка цифровой автоматизированной системы университета", x: 62, y: 176, w: 590, h: 210, fontSize: 48, bold: true, color: C.ink, typeface: ctx.fonts.title }});
  ctx.addText(slide, {{ text: "Якименко Никита Дмитриевич\\n09.04.01 Информатика и вычислительная техника", x: 64, y: 548, w: 520, h: 62, fontSize: 20, color: C.ink }});
  await phone(slide, ctx, {js(img["role"])}, 760, 70, 208, 462, "Актуальный экран выбора роли");
  await phone(slide, ctx, {js(img["auth"])}, 986, 118, 166, 370, "Актуальный экран авторизации");
  metric(slide, ctx, "15", "слайдов для защиты", 656, 556, 180, C.cyan);
  metric(slide, ctx, "APK", "скрины из текущей сборки", 858, 556, 230, C.mint);
  return slide;
}}
'''
    slides["slide-02.mjs"] = f'''
import {{ C, header, bullet, metric, phone }} from "./theme.mjs";
export async function slide02(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "АКТУАЛЬНОСТЬ", "Система закрывает разрыв между учебными данными и ежедневными действиями пользователей", 2);
  bullet(slide, ctx, "Расписание, новости, успеваемость и посещаемость должны быть доступны из одного мобильного сценария.", 82, 198, 520);
  bullet(slide, ctx, "Ручной учет посещаемости снижает прозрачность контроля и увеличивает нагрузку на преподавателя.", 82, 286, 520, C.mint);
  bullet(slide, ctx, "Роли студента и преподавателя требуют разных экранов и разных прав доступа.", 82, 374, 520, C.violet);
  await phone(slide, ctx, {js(img["role"])}, 744, 160, 214, 475, "Выбор роли");
  metric(slide, ctx, "3 роли", "студент, преподаватель, редактор новостей", 968, 190, 210, C.cyan);
  metric(slide, ctx, "4 модуля", "профиль, расписание, новости, посещаемость", 968, 306, 210, C.mint);
  metric(slide, ctx, "1 вход", "единая авторизация в приложении", 968, 422, 210, C.violet);
  return slide;
}}
'''
    slides["slide-03.mjs"] = f'''
import {{ C, header, panel, chip }} from "./theme.mjs";
export async function slide03(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "НАУЧНЫЙ АППАРАТ", "Цель работы — спроектировать и реализовать прототип цифровой системы университета", 3);
  const items = [
    ["Объект", "процесс цифрового сопровождения учебной деятельности в университете"],
    ["Предмет", "методы и средства автоматизации расписания, учебных данных, посещаемости и новостей"],
    ["Цель", "создание мобильного приложения и подготовка структуры для backend-интеграции"],
  ];
  items.forEach((it, i) => {{
    const y = 190 + i * 122;
    panel(slide, ctx, 92, y, 1020, 92);
    chip(slide, ctx, it[0], 122, y + 26, 140, i === 0 ? C.cyan : i === 1 ? C.mint : C.violet);
    ctx.addText(slide, {{ text: it[1], x: 300, y: y + 22, w: 720, h: 46, fontSize: 22, color: C.ink }});
  }});
  ctx.addText(slide, {{ text: "Итоговый артефакт: Android-приложение с ролевой моделью, учебными экранами, QR-профилем и модулем посещаемости.", x: 100, y: 574, w: 970, h: 42, fontSize: 22, bold: true, color: C.cyan }});
  return slide;
}}
'''
    slides["slide-04.mjs"] = '''
import { C, header, panel } from "./theme.mjs";
export async function slide04(presentation, ctx) {
  const slide = presentation.slides.add();
  header(slide, ctx, "ЗАДАЧИ", "Работа собрана как полный цикл: от анализа до проверенного прототипа", 4);
  const steps = [
    ["01", "Анализ", "предметная область, роли, существующие решения"],
    ["02", "Проектирование", "архитектура, модель данных, сценарии посещаемости"],
    ["03", "Реализация", "Android-клиент, личные кабинеты, расписание, новости"],
    ["04", "Проверка", "unit-тесты, debug-сборка, пользовательские сценарии"],
    ["05", "Внедрение", "REST API, Ktor, PostgreSQL как направление развития"],
  ];
  steps.forEach((s, i) => {
    const x = 74 + i * 224;
    panel(slide, ctx, x, 210, 188, 286);
    ctx.addText(slide, { text: s[0], x: x + 18, y: 232, w: 64, h: 32, fontSize: 28, bold: true, color: i % 2 ? C.mint : C.cyan });
    ctx.addText(slide, { text: s[1], x: x + 18, y: 294, w: 148, h: 34, fontSize: 24, bold: true, color: C.ink });
    ctx.addText(slide, { text: s[2], x: x + 18, y: 350, w: 148, h: 92, fontSize: 16, color: C.muted });
  });
  return slide;
}
'''
    slides["slide-05.mjs"] = f'''
import {{ C, header, phone, panel }} from "./theme.mjs";
export async function slide05(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "РОЛЕВАЯ МОДЕЛЬ", "Пользователь выбирает роль до входа, а интерфейс подстраивается под доступные сценарии", 5);
  await phone(slide, ctx, {js(img["role"])}, 86, 162, 218, 484, "Выбор роли");
  const roles = [
    ["Студент", "личный профиль, расписание, новости, оценки и история посещаемости", C.cyan],
    ["Преподаватель", "группы, расписание, сессии посещаемости, студенты и аналитика", C.mint],
    ["Редактор новостей", "управление информационной лентой без доступа к учебным данным", C.violet],
  ];
  roles.forEach((r, i) => {{
    const y = 186 + i * 130;
    panel(slide, ctx, 390, y, 690, 92);
    ctx.addText(slide, {{ text: r[0], x: 420, y: y + 18, w: 220, h: 28, fontSize: 24, bold: true, color: r[2] }});
    ctx.addText(slide, {{ text: r[1], x: 660, y: y + 18, w: 360, h: 44, fontSize: 18, color: C.ink }});
  }});
  return slide;
}}
'''
    slides["slide-06.mjs"] = f'''
import {{ C, header, phone, arrow }} from "./theme.mjs";
export async function slide06(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "СЦЕНАРИЙ ВХОДА", "Путь пользователя короткий: роль → авторизация → личный кабинет", 6);
  await phone(slide, ctx, {js(img["role"])}, 94, 170, 184, 410, "Роль");
  await phone(slide, ctx, {js(img["auth"])}, 500, 170, 184, 410, "Авторизация");
  await phone(slide, ctx, {js(img["student_profile"])}, 906, 170, 184, 410, "Профиль");
  arrow(slide, ctx, 310, 374, 454, 374);
  arrow(slide, ctx, 716, 374, 860, 374);
  ctx.addText(slide, {{ text: "Выбор роли", x: 104, y: 602, w: 170, h: 26, fontSize: 18, bold: true, color: C.cyan, align: "center" }});
  ctx.addText(slide, {{ text: "Проверка учетных данных", x: 470, y: 602, w: 240, h: 26, fontSize: 18, bold: true, color: C.mint, align: "center" }});
  ctx.addText(slide, {{ text: "Экран по правам", x: 900, y: 602, w: 200, h: 26, fontSize: 18, bold: true, color: C.violet, align: "center" }});
  return slide;
}}
'''
    slides["slide-07.mjs"] = '''
import { C, header, panel, arrow } from "./theme.mjs";
export async function slide07(presentation, ctx) {
  const slide = presentation.slides.add();
  header(slide, ctx, "АРХИТЕКТУРА", "MVVM снижает связность и готовит приложение к подключению backend", 7);
  const layers = [
    ["Fragment / UI", "экраны и действия пользователя", C.cyan],
    ["ViewModel", "состояние экрана и бизнес-события", C.violet],
    ["Repository", "единый интерфейс к данным", C.mint],
    ["DataSource", "in-memory сейчас, remote позже", C.amber],
  ];
  layers.forEach((l, i) => {
    const y = 184 + i * 92;
    panel(slide, ctx, 170, y, 840, 62);
    ctx.addText(slide, { text: l[0], x: 204, y: y + 14, w: 220, h: 28, fontSize: 23, bold: true, color: l[2] });
    ctx.addText(slide, { text: l[1], x: 470, y: y + 17, w: 410, h: 22, fontSize: 18, color: C.ink });
    if (i < layers.length - 1) arrow(slide, ctx, 590, y + 70, 590, y + 86, C.cyan);
  });
  ctx.addText(slide, { text: "Результат: UI можно развивать отдельно от источников данных, а локальную демонстрацию заменить серверной интеграцией.", x: 150, y: 576, w: 900, h: 44, fontSize: 22, bold: true, color: C.cyan, align: "center" });
  return slide;
}
'''
    slides["slide-08.mjs"] = '''
import { C, header, panel } from "./theme.mjs";
export async function slide08(presentation, ctx) {
  const slide = presentation.slides.add();
  header(slide, ctx, "МОДЕЛЬ ДАННЫХ", "Центральная сущность User связывает учебные роли, расписание и посещаемость", 8);
  const nodes = [
    ["USER", 496, 232, C.cyan, "id, email, role, group"],
    ["GROUP", 188, 180, C.mint, "code, name"],
    ["SCHEDULE", 804, 180, C.violet, "subject, time, teacher"],
    ["GRADE", 188, 430, C.amber, "student, subject, score"],
    ["NEWS", 496, 430, C.blue, "title, date, author"],
    ["ATTENDANCE", 804, 430, C.danger, "session, student, status"],
  ];
  nodes.forEach((n) => {
    panel(slide, ctx, n[1], n[2], 194, 82);
    ctx.addText(slide, { text: n[0], x: n[1] + 18, y: n[2] + 14, w: 160, h: 24, fontSize: 22, bold: true, color: n[3] });
    ctx.addText(slide, { text: n[4], x: n[1] + 18, y: n[2] + 48, w: 160, h: 20, fontSize: 13, color: C.muted });
  });
  const links = [[382,222,496,264],[690,264,804,222],[382,472,496,472],[590,314,590,430],[690,472,804,472],[590,314,900,430]];
  links.forEach((l) => ctx.addShape(slide, { x: l[0], y: l[1], w: l[2]-l[0], h: 2, fill: "#40658D", line: { fill: "#40658D", width: 0 } }));
  return slide;
}
'''
    slides["slide-09.mjs"] = f'''
import {{ C, header, phone, panel }} from "./theme.mjs";
export async function slide09(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "ЛИЧНЫЙ КАБИНЕТ СТУДЕНТА", "Студент видит профиль, QR-пропуск, посещаемость и учебные сведения", 9);
  await phone(slide, ctx, {js(img["student_profile"])}, 92, 136, 236, 524, "Профиль студента");
  await phone(slide, ctx, {js(img["student_schedule"])}, 484, 150, 210, 468, "Расписание студента");
  await phone(slide, ctx, {js(img["student_news"])}, 850, 150, 210, 468, "Новости кампуса");
  panel(slide, ctx, 350, 522, 114, 70); ctx.addText(slide, {{ text: "QR\\nпрофиль", x: 368, y: 536, w: 80, h: 36, fontSize: 17, bold: true, color: C.cyan, align: "center" }});
  panel(slide, ctx, 714, 522, 114, 70); ctx.addText(slide, {{ text: "учебное\\nрасписание", x: 726, y: 536, w: 90, h: 36, fontSize: 16, bold: true, color: C.mint, align: "center" }});
  panel(slide, ctx, 1082, 522, 114, 70); ctx.addText(slide, {{ text: "новости\\nкампуса", x: 1098, y: 536, w: 80, h: 36, fontSize: 16, bold: true, color: C.violet, align: "center" }});
  return slide;
}}
'''
    slides["slide-10.mjs"] = f'''
import {{ C, header, phone, bullet }} from "./theme.mjs";
export async function slide10(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "КАБИНЕТ ПРЕПОДАВАТЕЛЯ", "Преподаватель работает с закрепленными группами и управляет расписанием", 10);
  await phone(slide, ctx, {js(img["teacher_profile"])}, 116, 134, 236, 524, "Профиль преподавателя");
  await phone(slide, ctx, {js(img["teacher_schedule"])}, 430, 134, 236, 524, "Расписание преподавателя");
  bullet(slide, ctx, "профиль показывает закрепленные группы и QR-идентификацию", 736, 226, 360, C.cyan);
  bullet(slide, ctx, "расписание содержит действия редактирования и переход в посещаемость", 736, 328, 360, C.mint);
  bullet(slide, ctx, "один преподаватель может переключаться между группами CS-101 и CS-102", 736, 430, 360, C.violet);
  return slide;
}}
'''
    slides["slide-11.mjs"] = f'''
import {{ C, header, phone, metric }} from "./theme.mjs";
export async function slide11(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "МОДУЛЬ ПОСЕЩАЕМОСТИ", "Сессия занятия показывает прогресс, риск группы и список студентов для отметки", 11);
  await phone(slide, ctx, {js(img["attendance"])}, 98, 136, 258, 574, "Сессия посещаемости");
  await phone(slide, ctx, {js(img["attendance_students"])}, 438, 136, 258, 574, "Студенты группы");
  metric(slide, ctx, "62%", "средняя посещаемость группы", 786, 214, 270, C.cyan);
  metric(slide, ctx, "2 студента", "показаны в группе CS-101", 786, 336, 270, C.mint);
  metric(slide, ctx, "риски", "высокий и средний уровень", 786, 458, 270, C.danger);
  return slide;
}}
'''
    slides["slide-12.mjs"] = f'''
import {{ C, header, phone, bullet }} from "./theme.mjs";
export async function slide12(presentation, ctx) {{
  const slide = presentation.slides.add();
  header(slide, ctx, "АНАЛИТИКА И КОНТРОЛЬ", "После отметки система обновляет статус сессии и формирует основу аналитики", 12);
  await phone(slide, ctx, {js(img["attendance_marked"])}, 118, 132, 274, 610, "Отмеченная посещаемость");
  bullet(slide, ctx, "кнопка массовой отметки сокращает ручные действия преподавателя", 496, 230, 460, C.cyan);
  bullet(slide, ctx, "статусы студентов превращаются в метрики посещаемости", 496, 330, 460, C.mint);
  bullet(slide, ctx, "рисковая группа видна до закрытия занятия и может быть обработана оперативно", 496, 430, 460, C.danger);
  ctx.addText(slide, {{ text: "Этот экран снят с актуальной debug-сборки приложения на эмуляторе.", x: 496, y: 560, w: 520, h: 34, fontSize: 20, bold: true, color: C.violet }});
  return slide;
}}
'''
    slides["slide-13.mjs"] = '''
import { C, header, panel, metric } from "./theme.mjs";
export async function slide13(presentation, ctx) {
  const slide = presentation.slides.add();
  header(slide, ctx, "ТЕХНОЛОГИИ", "Стек выбран так, чтобы прототип был демонстрационным сейчас и расширяемым дальше", 13);
  const stack = [
    ["Android", "мобильный клиент"],
    ["Kotlin", "основной язык реализации"],
    ["XML + ViewBinding", "интерфейс и связка с кодом"],
    ["MVVM", "структура экранов"],
    ["Repository", "изоляция источников данных"],
    ["Retrofit / Ktor", "переход к REST backend"],
    ["PostgreSQL", "постоянное хранилище"],
    ["JUnit", "unit-тесты логики"],
  ];
  stack.forEach((s, i) => {
    const x = 84 + (i % 4) * 270;
    const y = 194 + Math.floor(i / 4) * 158;
    panel(slide, ctx, x, y, 232, 104);
    ctx.addText(slide, { text: s[0], x: x + 18, y: y + 18, w: 190, h: 26, fontSize: 23, bold: true, color: i % 2 ? C.mint : C.cyan });
    ctx.addText(slide, { text: s[1], x: x + 18, y: y + 56, w: 190, h: 32, fontSize: 15, color: C.muted });
  });
  metric(slide, ctx, "debug APK", "собран перед созданием презентации", 458, 534, 320, C.violet);
  return slide;
}
'''
    slides["slide-14.mjs"] = '''
import { C, header, panel, bullet } from "./theme.mjs";
export async function slide14(presentation, ctx) {
  const slide = presentation.slides.add();
  header(slide, ctx, "НАДЕЖНОСТЬ И ВНЕДРЕНИЕ", "Проект готов к развитию от локального прототипа к серверной системе", 14);
  panel(slide, ctx, 88, 190, 330, 330);
  ctx.addText(slide, { text: "Проверка", x: 124, y: 226, w: 220, h: 32, fontSize: 28, bold: true, color: C.cyan });
  bullet(slide, ctx, "unit-тесты бизнес-логики", 124, 292, 230, C.cyan);
  bullet(slide, ctx, "debug-сборка приложения", 124, 370, 230, C.mint);
  panel(slide, ctx, 478, 190, 330, 330);
  ctx.addText(slide, { text: "Безопасность", x: 514, y: 226, w: 220, h: 32, fontSize: 28, bold: true, color: C.mint });
  bullet(slide, ctx, "ролевые ограничения доступа", 514, 292, 230, C.cyan);
  bullet(slide, ctx, "QR-профиль и HMAC-подпись", 514, 370, 230, C.mint);
  panel(slide, ctx, 868, 190, 330, 330);
  ctx.addText(slide, { text: "Внедрение", x: 904, y: 226, w: 220, h: 32, fontSize: 28, bold: true, color: C.violet });
  bullet(slide, ctx, "REST API на Ktor", 904, 292, 230, C.cyan);
  bullet(slide, ctx, "PostgreSQL для данных", 904, 370, 230, C.mint);
  return slide;
}
'''
    slides["slide-15.mjs"] = f'''
import {{ C, bg, phone, metric }} from "./theme.mjs";
export async function slide15(presentation, ctx) {{
  const slide = presentation.slides.add();
  bg(slide, ctx);
  ctx.addText(slide, {{ text: "Итог работы", x: 76, y: 54, w: 360, h: 40, fontSize: 28, bold: true, color: C.cyan }});
  ctx.addText(slide, {{ text: "Разработан демонстрационный прототип цифровой системы университета", x: 76, y: 118, w: 720, h: 124, fontSize: 42, bold: true, color: C.ink, typeface: ctx.fonts.title }});
  metric(slide, ctx, "единый вход", "роль выбирается до авторизации", 84, 308, 250, C.cyan);
  metric(slide, ctx, "учебные модули", "профиль, расписание, новости", 368, 308, 250, C.mint);
  metric(slide, ctx, "посещаемость", "сессии, статусы, риск-группы", 652, 308, 250, C.violet);
  ctx.addText(slide, {{ text: "Практическая ценность: меньше ручных операций, прозрачнее контроль, удобнее доступ к учебной информации.", x: 86, y: 506, w: 800, h: 56, fontSize: 24, bold: true, color: C.cyan }});
  await phone(slide, ctx, {js(img["student_profile"])}, 956, 100, 190, 422, "Итоговый экран приложения");
  ctx.addText(slide, {{ text: "Спасибо за внимание", x: 86, y: 610, w: 500, h: 38, fontSize: 30, bold: true, color: C.ink }});
  return slide;
}}
'''
    for name, content in slides.items():
        (SLIDES / name).write_text(content.strip() + "\n", encoding="utf-8")


def main() -> None:
    if WORKSPACE.exists():
        shutil.rmtree(WORKSPACE)
    SLIDES.mkdir(parents=True, exist_ok=True)
    write_text_files()
    img = copy_assets()
    write_theme()
    write_slides(img)
    print(json.dumps({"workspace": str(WORKSPACE), "output": str(OUTPUT), "slides": 15, "assets": list(img)}, ensure_ascii=False, indent=2))


if __name__ == "__main__":
    main()
