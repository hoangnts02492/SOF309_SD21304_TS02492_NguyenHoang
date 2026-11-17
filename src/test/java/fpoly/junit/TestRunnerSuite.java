package fpoly.junit;

import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

public class TestRunnerSuite {
    public static void main(String[] args) {
        Result result = JUnitCore.runClasses(JunitTest.class);
        for (Failure failure : result.getFailures()) {
            System.out.println(failure.toString());
        }
        System.out.println("Runs: " + result.getRunCount() + "/3");
        System.out.println("Errors/Failures: " + result.getFailureCount());
        System.out.println("Result==" + result.wasSuccessful());
    }
}
