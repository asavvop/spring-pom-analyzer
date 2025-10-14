package com.rag.dependencies.Services;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class QueryService {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private ChatModel chatModel;

    private final PromptTemplate promptTemplate = new PromptTemplate("""
        You are an assistant answering questions based on code depepndency data.
        Use the following context to answer precisely:

        Context:
        {context}

        Question:
        {question}
    """);

    public String ask(String question) {
        // Step 1: Retrieve similar chunks from vector store
         // Retrieve documents similar to a query
        List<Document> relatedDocs = this.vectorStore
                .similaritySearch(SearchRequest.builder().query(question).build());

        String context = relatedDocs.stream()
                .map(Document::getFormattedContent)
                .reduce("", (a, b) -> a + "\n" + b);

        // Step 2: Build the prompt with context
        String prompt = promptTemplate.render(Map.of(
            "context", context,
            "question", question
        ));

        // Step 3: Call the LLM
        return chatModel.call(prompt);
    }
}
