package mikhailov.dev.demo;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SelfInvocationRunner implements CommandLineRunner {
    private final SelfInvocationDemo demo;

    @Override
    public void run(String... args) {
        demo.outerMethod();
        demo.innerMethod();
    }
}
