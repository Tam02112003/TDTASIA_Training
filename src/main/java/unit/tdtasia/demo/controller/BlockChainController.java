package unit.tdtasia.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import unit.tdtasia.demo.service.BlockChainServices;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;


@RestController
@RequestMapping("api/blocks")
@Tag(name = "Block Chain API", description = "Management of Block Chain")
public class BlockChainController {
    private final BlockChainServices blockChainServices;

    public BlockChainController(BlockChainServices blockChainServices) {
        this.blockChainServices = blockChainServices;
    }

    @Operation(
            summary = "Get all block chain in database",
            description = "Get all block chain in database",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Fetched all blocks successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/chain")
    @ApiResponseWrapper("Fetched all blocks successfully")
    public Object getChain() {
        return blockChainServices.getChain();
    }
    @Operation(
            summary = "Check chain validity",
            description = "Check this chain is valid or not",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Checked chain validity successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            }
    )
    @GetMapping("/is-valid")
    @ApiResponseWrapper("Checked chain validity successfully")
    public Object isChainValid() {
        return blockChainServices.isChainValid();
    }
    @Operation(
            summary = "Add new block to chain",
            description = "Add new block to chain",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Added block and mined successfully"),
                    @ApiResponse(responseCode = "500", description = "Internal server error")
            },
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody
    )
    @PostMapping("/add")
    @ApiResponseWrapper("Added block and mined successfully")
    public Object addBlock(String data) {
        return blockChainServices.addBlock(data);
    }
}
