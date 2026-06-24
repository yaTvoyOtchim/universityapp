from pathlib import Path

from docx import Document


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def has_page_break(paragraph):
    return bool(paragraph._p.xpath(".//w:br[@w:type='page']"))


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def main():
    doc = Document(DOCX)
    for idx, paragraph in reversed(list(enumerate(doc.paragraphs[:-1]))):
        if not paragraph.text.strip() and has_page_break(paragraph):
            if doc.paragraphs[idx + 1].text.strip() == "СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ":
                delete_paragraph(paragraph)
                break
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
