package volleyball.stats.backend.tournament;

public enum TournamentStatus {
    SCHEDULED(1),
    CONFIRMED(2),
    RUNNING(3),
    FINISHED(4),
    CANCELED(5);

    private int visCode;

    TournamentStatus(int visCode){
        this.visCode = visCode;
    }

    public int getVisCode() {
        return visCode;
    }
}
