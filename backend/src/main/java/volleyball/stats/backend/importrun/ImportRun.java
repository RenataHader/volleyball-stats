package volleyball.stats.backend.importrun;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Entity
@Table(name = "import_run")
public class ImportRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String season;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    @Enumerated(EnumType.STRING) private ImportStatus status;
    private Integer recordsCreated = 0;
    private Integer recordsUpdated = 0;
    private String errorMessage;

    protected ImportRun() {}

    public static ImportRun start(String season) {
        var r = new ImportRun();
        r.season = season; r.startTime = OffsetDateTime.now(); r.status = ImportStatus.RUNNING;
        return r;
    }
    public void success(int created, int updated, String note) {
        status = ImportStatus.SUCCESS; endTime = OffsetDateTime.now();
        recordsCreated = created; recordsUpdated = updated; errorMessage = note;
    }
    public void fail(String message) {
        status = ImportStatus.FAILED; endTime = OffsetDateTime.now(); errorMessage = message;
    }
}
