import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Перетворює рядки вхідного файла на об'єкти {@link Learner}. */
public final class StudentParser {

    /**
     * Результат розбору.
     *
     * @param repository сховище, у яке відразу потрапили коректні студенти
     * @param errors повідомлення про пропущені рядки (з номером і причиною)
     */
    public record ParseResult(Repository<Learner> repository, List<String> errors) {
        /** Робить незмінну копію списку помилок. */
        public ParseResult {
            Objects.requireNonNull(repository, "сховище не може бути null");
            errors = List.copyOf(errors);
        }
    }

    /* Забороняє створення екземплярів службового класу. */
    private StudentParser() {
    }

    /**
     * Розбирає рядки й кладе коректних студентів у {@link Repository}. Хибний
     * рядок не зупиняє програму й не потрапляє до сховища: його номер і
     * причина додаються до списку помилок.
     *
     * @param lines рядки файла
     * @return сховище коректних студентів та помилки
     */
    public static ParseResult parse(List<String> lines) {
        Repository<Learner> repository = new Repository<>();
        List<String> errors = new ArrayList<>();
        for (int lineNumber = 1; lineNumber <= lines.size(); lineNumber++) {
            String line = lines.get(lineNumber - 1);
            try {
                // Об'єкт додається до сховища лише після успішної перевірки.
                repository.add(LearnerFactory.fromCsv(line));
            } catch (IllegalArgumentException exception) {
                // Номер рядка відомий лише циклу читання, а не фабриці.
                errors.add("Рядок %d: %s".formatted(lineNumber, exception.getMessage()));
            }
        }
        return new ParseResult(repository, errors);
    }
}
