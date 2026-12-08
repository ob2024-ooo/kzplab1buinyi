import java.nio.file.Path;
import java.util.List;

/**
 * Збереження реєстру у CSV в основному сценарії програми: студенти кладуться
 * у {@link Repository}, записуються {@link CsvExporter}, читаються
 * {@link LearnerCsvImporter} і порівнюються з початковими записами.
 */
public final class RegistryExport {

    /**
     * Результат збереження.
     *
     * @param count       кількість записаних записів
     * @param roundTripOk {@code true}, якщо прочитаний список дорівнює записаному
     */
    public record Result(int count, boolean roundTripOk) {
    }

    /* Забороняє створення екземплярів службового класу. */
    private RegistryExport() {
    }

    /**
     * Перетворює студентів на {@link LearnerRecord}, зберігає їх у файл і перевіряє
     * відновлення. Порожній реєстр дає файл лише із заголовком.
     *
     * @param students коректні студенти з основного сценарію
     * @param file     файл CSV
     * @return кількість записів і результат порівняння
     * @throws CsvExportException помилка експорту чи імпорту (з причиною)
     */
    public static Result saveAndVerify(List<Learner> students, Path file)
            throws CsvExportException {
        Repository<LearnerRecord> repository = new Repository<>();
        for (Learner learner : students) {
            repository.add(LearnerRecord.from(learner));
        }
        List<LearnerRecord> original = repository.all();
        new CsvExporter<>(LearnerRecord.class).write(file, original);
        List<LearnerRecord> restored = LearnerCsvImporter.read(file);
        return new Result(original.size(), original.equals(restored));
    }

    /**
     * Читає CSV, створений експортом, у нове сховище записів.
     *
     * @param file файл CSV
     * @return сховище з усіма прочитаними записами
     * @throws CsvExportException помилка читання чи формату
     */
    public static Repository<LearnerRecord> load(Path file) throws CsvExportException {
        Repository<LearnerRecord> repository = new Repository<>();
        for (LearnerRecord record : LearnerCsvImporter.read(file)) {
            repository.add(record);
        }
        return repository;
    }
}
