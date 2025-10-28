import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class ExpiryDateDocumentFilter extends DocumentFilter {

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string == null) return;

        StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        sb.insert(offset, string);

        if (!isValid(sb.toString())) return;

        if (sb.length() == 2 && offset == 2) {
            super.insertString(fb, offset, "/" + string, attr);
        } else {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text == null) return;

        StringBuilder sb = new StringBuilder(fb.getDocument().getText(0, fb.getDocument().getLength()));
        sb.replace(offset, offset + length, text);

        if (!isValid(sb.toString())) return;

        if (fb.getDocument().getLength() == 1 && text.length() == 1) {
            super.replace(fb, offset, length, text + "/", attrs);
        } else {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean isValid(String text) {
        // Allow only digits and slashes, and limit length to 5 (MM/YY)
        return text.matches("^[0-9/]*$") && text.length() <= 5;
    }
}
