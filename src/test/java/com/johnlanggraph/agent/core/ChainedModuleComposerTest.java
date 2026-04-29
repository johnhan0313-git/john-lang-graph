package com.johnlanggraph.agent.core;

import com.johnlanggraph.agent.runtime.AgentRun;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ChainedModuleComposerTest {

    static final class StringListState extends AgentState {
        static final String MESSAGES = "messages";
        static final Map<String, Channel<?>> SCHEMA = Map.of(
                MESSAGES, Channels.appender(ArrayList::new));

        StringListState(Map<String, Object> data) {
            super(data);
        }

        @SuppressWarnings("unchecked")
        List<String> lines() {
            return this.<List<String>>value(MESSAGES).orElse(List.of());
        }
    }

    static final class ModuleAlpha implements ChainedAgentModule<StringListState> {
        @Override
        public void register(GraphContribution<StringListState> ctx) throws GraphStateException {
            ctx.addSyncNode("n", s -> Map.of(StringListState.MESSAGES, "alpha"));
        }

        @Override
        public String entryNode() {
            return "n";
        }

        @Override
        public String exitNode() {
            return "n";
        }
    }

    static final class ModuleBeta implements ChainedAgentModule<StringListState> {
        @Override
        public void register(GraphContribution<StringListState> ctx) throws GraphStateException {
            ctx.addSyncNode("n", s -> Map.of(StringListState.MESSAGES, "beta"));
        }

        @Override
        public String entryNode() {
            return "n";
        }

        @Override
        public String exitNode() {
            return "n";
        }
    }

    @Test
    void chainsTwoModules() throws Exception {
        var graph = ChainedModuleComposer.compose(
                StringListState.SCHEMA,
                StringListState::new,
                List.of(new ModuleAlpha(), new ModuleBeta()));
        var compiled = graph.compile();
        var end = AgentRun.invoke(compiled, Map.of(StringListState.MESSAGES, "go"));
        var st = (StringListState) end;
        var lines = st.lines();
        assertTrue(lines.contains("go"), lines::toString);
        assertTrue(lines.contains("alpha"), lines::toString);
        assertTrue(lines.contains("beta"), lines::toString);
    }
}
