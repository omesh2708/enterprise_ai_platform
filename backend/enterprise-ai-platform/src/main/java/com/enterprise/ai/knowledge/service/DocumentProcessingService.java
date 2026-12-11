package com.enterprise.ai.knowledge.service;

import com.enterprise.ai.ai.service.DocumentEmbeddingService;
import com.enterprise.ai.knowledge.entity.DocumentStatus;
import com.enterprise.ai.knowledge.repository.DocumentRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DocumentProcessingService {

    private final DocumentProcessingWorker worker;
    private final DocumentRepository repository;
    private final DocumentEmbeddingService documentEmbeddingService;

    public DocumentProcessingService(
            DocumentProcessingWorker worker,
            DocumentRepository repository, DocumentEmbeddingService documentEmbeddingService
    ) {
        this.worker = worker;
        this.repository = repository;
        this.documentEmbeddingService = documentEmbeddingService;
    }

//    public void scheduleProcessing(UUID documentId, String email) {
//        processAsync(documentId,email);
//    }

    @Async("documentTaskExecutor")
    public void processAsync(UUID documentId, String email) {

        try {
            worker.process(documentId);
            int count = documentEmbeddingService.generateEmbeddings(
                    documentId,
                    email
            );
        } catch (Exception exception) {
            markFailed(documentId);
        }
    }

    @Transactional
    public void markFailed(UUID documentId) {
        repository.findById(documentId).ifPresent(document -> {
            document.setStatus(DocumentStatus.FAILED);
            document.setErrorMessage(
                    "Document processing failed"
            );
        });
    }
}