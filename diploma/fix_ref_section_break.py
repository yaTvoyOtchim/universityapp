from pathlib import Path

from docx import Document


ROOT = Path(__file__).resolve().parent
DOCX = ROOT / "yakimenko_diploma_gost_75_pages.docx"


def delete_paragraph(paragraph):
    element = paragraph._element
    element.getparent().remove(element)
    paragraph._p = paragraph._element = None


def main():
    doc = Document(DOCX)
    first = doc.paragraphs[0]
    if not first.text.strip() and first._p.xpath(".//w:sectPr"):
        delete_paragraph(first)
    doc.save(DOCX)
    print(DOCX)


if __name__ == "__main__":
    main()
