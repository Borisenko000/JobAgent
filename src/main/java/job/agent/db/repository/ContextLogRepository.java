package job.agent.db.repository;

import job.agent.db.entity.ContextLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContextLogRepository extends JpaRepository<ContextLog, Long> {

    /** Последние 10 записей — для отображения истории изменений контекста */
    List<ContextLog> findTop10ByOrderByLoggedAtDesc();
}
