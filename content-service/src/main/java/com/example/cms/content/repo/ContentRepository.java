package com.example.cms.content.repo;
import com.example.cms.content.domain.Content; import org.springframework.data.jpa.repository.JpaRepository;
public interface ContentRepository extends JpaRepository<Content, Long> {}
