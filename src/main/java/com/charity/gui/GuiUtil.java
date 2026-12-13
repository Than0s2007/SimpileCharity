package com.charity.gui;
 
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
 
public final class GuiUtil {
 
    private GuiUtil() {}
 
    // خط موحد للبرنامج
    public static void configureTheme() {
        Font font = new Font(Font.DIALOG, Font.PLAIN, 14);
        // مفتاح defaultFont مش بيتقرأ في الـ Look and Feel العادي،
        // فبنغيّر كل خطوط الواجهة الفعلية (Label/Button/TextField/Table ... إلخ).
        for (Object key : UIManager.getDefaults().keySet().toArray()) {
            if (key != null && key.toString().endsWith(".font")) {
                UIManager.put(key, font);
            }
        }
        UIManager.put("OptionPane.messageFont", font);
        UIManager.put("OptionPane.buttonFont", font);
    }
 
    // ---------- رسائل ----------
    public static void showError(Component parent, Exception e) {
        String message = e.getMessage();
        if (message == null || message.isBlank()) {
            message = "حدث خطأ غير متوقع";
        }

        // الـ DAOs بتلف أخطاء قاعدة البيانات، فبنعرض السبب الحقيقي.
        // لكن رسائل التحقق (IllegalArgument/IllegalState) واضحة ومش محتاجة تفاصيل SQL.
        boolean friendlyMessage = e instanceof IllegalArgumentException
                || e instanceof IllegalStateException;
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String detail = root.getMessage();
        if (!friendlyMessage && root != e && detail != null && !detail.isBlank()
                && !message.contains(detail)) {
            message += "\n\nالتفاصيل: " + detail;
        }

        JOptionPane.showMessageDialog(parent, message, "خطأ", JOptionPane.ERROR_MESSAGE);
    }
 
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "معلومات", JOptionPane.INFORMATION_MESSAGE);
    }
 
    public static boolean confirm(Component parent, String message) {
        int answer = JOptionPane.showConfirmDialog(parent, message, "تأكيد", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }
 
    // ---------- الجدول ----------
    // بيرجع الرقم (العمود الأول) للصف المحدد، أو -1 لو مفيش صف محدد
    public static int getSelectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(table.getValueAt(row, 0).toString());
    }
 
    // ---------- قراءة النصوص ----------
    // نص فاضي -> null
    public static String emptyToNull(String text) {
        if (text == null) {
            return null;
        }
        String t = text.trim();
        return t.isEmpty() ? null : t;
    }
 
    // نص مطلوب: لو فاضي بيرمي خطأ
    public static String required(String text, String fieldName) {
        String t = emptyToNull(text);
        if (t == null) {
            throw new IllegalArgumentException("حقل " + fieldName + " مطلوب");
        }
        return t;
    }
 
    public static int parseInt(String text, String fieldName) {
        String t = required(text, fieldName);
        try {
            return Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " يجب أن يكون عددًا صحيحًا");
        }
    }
 
    // رقم اختياري: فاضي -> null
    public static Integer parseOptionalInt(String text, String fieldName) {
        if (emptyToNull(text) == null) {
            return null;
        }
        return parseInt(text, fieldName);
    }
 
    public static BigDecimal parseDecimal(String text, String fieldName) {
        String t = required(text, fieldName);
        try {
            return new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " يجب أن يكون رقمًا (مثال: 150.50)");
        }
    }

    // رقم مطلوب وأكبر من صفر (للمبالغ)
    public static BigDecimal parsePositiveDecimal(String text, String fieldName) {
        BigDecimal value = parseDecimal(text, fieldName);
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(fieldName + " يجب أن يكون أكبر من صفر");
        }
        return value;
    }
 
    // "a, b, c" -> [a, b, c] (بيدعم الفاصلة العربية "،" كمان)
    public static List<String> splitCsv(String text) {
        List<String> result = new ArrayList<>();
        if (text == null) {
            return result;
        }
        for (String part : text.split("[,،]")) {
            String p = part.trim();
            if (!p.isEmpty()) {
                result.add(p);
            }
        }
        return result;
    }

    // زي splitCsv بس من غير تكرار (مفيد لأرقام الهاتف)
    public static List<String> splitCsvDistinct(String text) {
        return new ArrayList<>(new java.util.LinkedHashSet<>(splitCsv(text)));
    }
 
    // "1, 2, 3" -> [1, 2, 3]
    public static List<Integer> splitIds(String text) {
        List<Integer> ids = new ArrayList<>();
        for (String part : splitCsv(text)) {
            ids.add(parseInt(part, "الرقم"));
        }
        return ids;
    }
}
 