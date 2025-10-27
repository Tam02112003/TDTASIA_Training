package unit.tdtasia.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @GetMapping("/error")
    public String triggerError() {
        throw new RuntimeException("Test 500 error from /debug/error");
    }
}

