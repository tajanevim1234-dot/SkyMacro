package skymacro.logic;

public class MacroState {
    public boolean running = false;
    public boolean started = false;
    public boolean goLeft = true;

    public long startTime = 0L;
    public long phaseStartTime = 0L;

    public boolean inForwardPhase = false;

    public long currentSideDuration = 0L;
    public long currentForwardDuration = 0L;

    public boolean inMicroPause = false;
    public long microPauseEndTime = 0L;
    public long nextMicroPauseTime = 0L;
    public long microPauseStartTime = 0L;
}