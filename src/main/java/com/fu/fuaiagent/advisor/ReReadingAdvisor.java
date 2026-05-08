package com.fu.fuaiagent.advisor;

import org.springframework.ai.chat.client.advisor.api.*;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Map;
//Reading Advisor
public class ReReadingAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    public AdvisedRequest before(AdvisedRequest advisedRequest){
        Map<String,Object> params = new HashMap<>(advisedRequest.userParams());
        params.put("re2_input_query",advisedRequest.userText());
        return AdvisedRequest.from(advisedRequest)
                .userText("""
                                {re2_input_query}
                                Read the question again: {re2_input_query}
                            """)
                .userParams(params)
                .build();

    }
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        return chain.nextAroundCall(before(advisedRequest));
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        return chain.nextAroundStream(before(advisedRequest));
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
