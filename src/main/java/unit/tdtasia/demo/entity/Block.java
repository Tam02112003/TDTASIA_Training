package unit.tdtasia.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import unit.tdtasia.demo.utils.hashing.HashUtils;

import java.time.Instant;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "blocks")
public class Block {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Lob
    @Column(nullable = false)
    private String data;

    @Lob
    @Column(nullable = false)
    private String hash;

    @Column(nullable = false)
    private Long index;

    @Column(nullable = false)
    private Long nonce;

    @Lob
    @Column(nullable = false)
    private String previousHash;

    @Column(nullable = false)
    private Long timestamp;

    // Difficulty level for mining blocks = (4 zeros at the beginning of the hash)
    @Transient
    private static final int DIFFICULTY = 4;

    public Block(Long index, String data, String previousHash) {
        this.index = index;
        this.timestamp = Instant.now().toEpochMilli();
        this.data = data;
        this.previousHash = previousHash;
        this.hash = calculateHash();
        this.nonce = 0L;
    }

    public String calculateHash() {
        String input = index + timestamp + data + previousHash + nonce;
        return HashUtils.sha256(input);
    }

    // Mining finding hash with leading zeros "0000" (difficulty)
    public String mineBlock() {
        String target = "0".repeat(DIFFICULTY);
        while (!calculateHash().substring(0, DIFFICULTY).equals(target)){
            nonce++;
        }
        return calculateHash();
    }

}
