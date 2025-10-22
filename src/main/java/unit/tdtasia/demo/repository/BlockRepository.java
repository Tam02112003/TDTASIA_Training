package unit.tdtasia.demo.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import unit.tdtasia.demo.entity.Block;

public interface BlockRepository extends JpaRepository<Block, Long> {
    Block findTopByOrderByIndexDesc();
}
