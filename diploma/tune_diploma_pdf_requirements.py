from pathlib import Path

from docx import Document
from docx.oxml.ns import qn


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def clear_paragraph(paragraph):
    for child in list(paragraph._p):
        if child.tag != qn("w:pPr"):
            paragraph._p.remove(child)


def copy_run_font(src_run, dst_run):
    dst_run.font.name = src_run.font.name
    if dst_run._element.rPr is not None and src_run._element.rPr is not None:
        fonts = src_run._element.rPr.rFonts
        if fonts is not None:
            dst_run._element.rPr.rFonts.set(qn("w:eastAsia"), fonts.get(qn("w:eastAsia")) or "Times New Roman")
    dst_run.font.size = src_run.font.size
    dst_run.font.bold = src_run.font.bold


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def merge_normative_citation(doc):
    marker = "Оформление пояснительной записки, списка источников"
    for idx, paragraph in enumerate(list(doc.paragraphs)):
        if marker in paragraph.text and idx > 0:
            citation_text = paragraph.text.strip()
            previous = doc.paragraphs[idx - 1]
            if citation_text not in previous.text:
                run = previous.add_run(" " + citation_text)
                if previous.runs:
                    copy_run_font(previous.runs[0], run)
            delete_paragraph(paragraph)
            return


def remove_extra_section_breaks(doc):
    prefixes = (
        "1 ",
        "2 ",
        "3 ",
        "ЗАКЛЮЧЕНИЕ",
        "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ",
    )
    for idx, paragraph in reversed(list(enumerate(doc.paragraphs[:-1]))):
        if paragraph.text.strip():
            continue
        if not has_page_break(paragraph):
            continue
        next_text = doc.paragraphs[idx + 1].text.strip()
        if next_text.startswith(prefixes):
            delete_paragraph(paragraph)


def main():
    doc = Document(DOCX)
    merge_normative_citation(doc)
    remove_extra_section_breaks(doc)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
