package ir.piana.cloud.financial.micro.usermanagement.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/echo")
public class EchoController {
    @GetMapping("/{name}")
    public String echo(@PathVariable("name") String anything) {
        return anything;
    }
}
