package volleyball.stats.backend.importrun;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@Entity
@Table(name = "import_run")
public class ImportRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long tournamentId;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;
    @Enumerated(EnumType.STRING) private ImportStatus status;
    private Integer recordsCreated = 0;
    private Integer recordsUpdated = 0;
    private int recordsFailed = 0;
    private String errorMessage;

    protected ImportRun() {}

    public static ImportRun start(Long tournamentId) {
        var r = new ImportRun();
        r.tournamentId  = tournamentId;
        r.startTime = OffsetDateTime.now();
        r.status = ImportStatus.RUNNING;
        return r;
    }
    public void success(int created, int updated, String note) {
        status = ImportStatus.SUCCESS;
        endTime = OffsetDateTime.now();
        recordsCreated = created;
        recordsUpdated = updated;
        recordsFailed = 0;
        errorMessage = note;
    }
    public void fail(int created, int updated, int failed, String message) {
        status = ImportStatus.FAILED;
        endTime = OffsetDateTime.now();
        recordsCreated = created;
        recordsUpdated = updated;
        recordsFailed = failed;
        errorMessage = message;
    }
}
