package com.fu.fuaiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.*;
import org.springframework.ai.chat.model.MessageAggregator;
import reactor.core.publisher.Flux;
//自定义日志拦截器
@Slf4j
public class MyLoggerAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    public AdvisedRequest before(AdvisedRequest advisedRequest) {
        log.info("ai request :{}",advisedRequest.userText());
        return advisedRequest;
    }
    public AdvisedResponse after(AdvisedResponse advisedResponse){
        log.info("ai response :{}",advisedResponse.response().getResult().getOutput().getText());
        return advisedResponse;
    }
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {

        advisedRequest = before(advisedRequest);
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        advisedResponse = after(advisedResponse);
        return advisedResponse;
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        advisedRequest = before(advisedRequest);
        // Flux 响应
        Flux<AdvisedResponse> advisedResponse = chain.nextAroundStream(advisedRequest);//调用下一个advisor
        return new MessageAggregator().aggregateAdvisedResponse(advisedResponse, this::after);//聚合响应
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
