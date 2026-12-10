package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgList;
    private final String logFilePath;

    public Repository(PrgState initial, String logFilePath) {
        this.prgList = new ArrayList<>(List.of(initial));   // only the main program
        this.logFilePath = logFilePath;
    }

    @Override public List<PrgState> getPrgList() { return new ArrayList<>(prgList); }

    @Override public void setPrgList(List<PrgState> prgList) { this.prgList = new ArrayList<>(prgList); }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (var logFile = new PrintWriter(
                new BufferedWriter(new FileWriter(logFilePath, true)))) {   // append
            logFile.println(state.toLogString());
        } catch (IOException e) {
            throw new RepositoryException("cannot write the log file " + logFilePath
                    + ": " + e.getMessage());
        }
    }
}

