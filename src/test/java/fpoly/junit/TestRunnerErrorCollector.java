package fpoly.junit;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

public class TestRunnerErrorCollector {
    public static void main(String[] args) {
        Result result = JUnitCore.runClasses(ErrorCollectorExample.class);

        for (Failure failure : result.getFailures()) {
            System.out.println(failure.toString());
        }

        System.out.println("Runs: " + result.getRunCount()
                + ", Failures/Errors collected: " + result.getFailureCount());
        System.out.println("Result==" + result.wasSuccessful());
    }
}

