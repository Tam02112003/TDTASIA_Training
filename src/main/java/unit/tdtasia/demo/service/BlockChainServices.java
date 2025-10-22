package unit.tdtasia.demo.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import unit.tdtasia.demo.entity.Block;
import unit.tdtasia.demo.repository.BlockRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BlockChainServices {
    private final BlockRepository blockRepository;

    public Block getLastestBlock(){
        Block lastest = blockRepository.findTopByOrderByIndexDesc();
        if (lastest ==null){
            Block genesis = new Block(0L, "Genesis Block", "0");
            return blockRepository.save(genesis);
        }
        return lastest;
    }
    public Block addBlock(String data){
        Block previous = getLastestBlock();
        Block newBlock = new Block(previous.getIndex()+1, data, previous.getHash());
        return blockRepository.save(newBlock);
    }

    public List<Block> getChain(){
        return blockRepository.findAll();
    }

    public boolean isChainValid(){
        List<Block> chain = getChain();
        for(int i= 1; i<chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);
            if (!current.getHash().equals(current.calculateHash())) {
                return false;
            }
            if (!current.getPreviousHash().equals(previous.getHash())) {
                return false;
            }
        }
        return true;

    }


}
