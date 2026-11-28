package com.yupi.yuaiagent.app;


import com.yupi.yuaiagent.advisor.MyLoggerAdvisor;
import com.yupi.yuaiagent.chatmemory.FileBasedChatMemory;
import com.yupi.yuaiagent.tools.DownloadResourceTool;
import com.yupi.yuaiagent.tools.NetworkQueryTool;
import com.yupi.yuaiagent.tools.PdfToolService;
import com.yupi.yuaiagent.tools.WebPageParserTool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: kwm
 * @Date: 2025/12/12/15:42
 * @Description:
 */
@Component
@Slf4j
public class LoveApp {

    private ChatClient chatClient;


    @Resource
    private ToolCallback[] allTools;
    private final String SYSTEMCTL_PROMPT = "你是一个恋爱助手";
    @Autowired
    private ChatClient.Builder chatClientBuilder;

    public LoveApp(ChatModel chatModel) {
        // 创建存储记忆的路径
        String dir = System.getProperty("user.dir") + "/chat-memory";
        // 存储实现方式
        FileBasedChatMemory chatMemory = new FileBasedChatMemory(dir);
        // 构建 ai客户端
        chatClient = ChatClient.builder(chatModel)
                // 设置提示词
                .defaultSystem(SYSTEMCTL_PROMPT)
                // 设置全局规则
                .defaultAdvisors(
                        // 记忆持久化
                        new MessageChatMemoryAdvisor(chatMemory),
                        // 将用户的提问发两次
//                        new ReReadingAdvisor(),
                        // 日志
                        new MyLoggerAdvisor())
                .build();
    }


    // AI基础对话，支持多轮对话记忆
    public String dochat(String message, String chatId) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec ->
                        spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
//                .tools(new Weathertool())
                .call()
                .chatResponse();

        String text = response.getResult().getOutput().getText();
        return text;
    }

    // AI基础对话，支持多轮对话记忆
    public Flux<String> dochatWithStream(String message, String chatId) {
        Flux<String> stringFlux = chatClient.prompt()
                .user(message)
                .advisors(spec ->
                        spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
//                .tools(new Weathertool())
                .stream()
                .content();


        return stringFlux;
    }





    // 快速定义一个类
    record LoveReport(String title, List<String> suggestions) {
    }

    ;

    // AI基础对话，（恋爱报告功能）
    public LoveReport dochatWithReport(String message, String chatId) {
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEMCTL_PROMPT + "每次恋爱对话结束后都会生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议是列表")
                .user(message)
                .advisors(s -> s.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 1))
                .call()
                .entity(LoveReport.class);

        System.out.println("text：{}" + loveReport);
        return loveReport;
    }

    // ai恋爱知识库问答功能

    @Resource
    private VectorStore LoveAppVectorStore;

    public String doChatWithRAG(String message, String chatId) {

        VectorStoreDocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.5)
                .topK(3)
                .vectorStore(LoveAppVectorStore)
                .build();

        RewriteQueryTransformer rewriteQueryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder.build().mutate())
                .build();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                // 相似检索增强
                .documentRetriever(documentRetriever)
                // 自动生成ai快速识别的句子
//                .queryTransformers(rewriteQueryTransformer)
                // 如果ai找不到上下文，指定默认输出的语句
//                .queryAugmenter(LoveAppEmpty.create())
                .build();


        String content = chatClient.prompt()
                .user(message)
                .advisors(spec ->
                        spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10)
                )
//                .advisors(new QuestionAnswerAdvisor(LoveAppVectorStore))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        return content;
    }

    // ai恋爱工具调用

    @Resource
    private ToolCallbackProvider toolCallbackProvider;
    public String doChatWithTool(String message, String chatId) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec ->
                        spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                                .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .tools(
//                        new Weathertool(),new FileOperationTool()
//                        new NetworkQueryTool(),
//                        new WebPageParserTool(),
//                        new DownloadResourceTool(),
//                        new PdfToolService(),
                        toolCallbackProvider
//                        allTools
                )


                .call()
                .chatResponse();
        String text = response.getResult().getOutput().getText();

//        System.out.println(text);
        return text;

    }


}
