package unit.tdtasia.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unit.tdtasia.demo.service.BlockChainServices;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;


@RestController
@RequestMapping("api/blocks")
public class BlockChainController {
    private BlockChainServices blockChainServices;

    public BlockChainController(BlockChainServices blockChainServices) {
        this.blockChainServices = blockChainServices;
    }

    @GetMapping("/chain")
    @ApiResponseWrapper("Fetched all blocks successfully")
    public Object getChain() {
        return blockChainServices.getChain();
    }

    @GetMapping("/is-valid")
    @ApiResponseWrapper("Checked chain validity successfully")
    public Object isChainValid() {
        return blockChainServices.isChainValid();
    }

    @PostMapping("/add")
    @ApiResponseWrapper("Added block and mined successfully")
    public Object addBlock(String data) {
        return blockChainServices.addBlock(data);
    }
}
