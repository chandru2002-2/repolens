package io.repolens.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.repolens.core.model.AnalysisResult;
import io.repolens.core.model.GraphView;
import io.repolens.core.model.Repository;
import io.repolens.core.model.RepositoryModel;
import io.repolens.core.model.SourceFile;
import io.repolens.core.model.Endpoint;
import io.repolens.core.model.Evidence;
import io.repolens.core.model.InferenceMethod;
import io.repolens.core.model.SourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalysisResponseMapperTest {

    @Test
    void mapsAndRoundTripsThroughJackson() throws Exception {
        RepositoryModel model = RepositoryModel.builder(Repository.local("r1", "demo", "/tmp/demo"))
                .addFile(new SourceFile("a.java", "java", "h", 10))
                .build();

        AnalysisResult result = new AnalysisResult("noop", "ok", List.of(), List.of(), List.of());
        GraphView graph = new GraphView(
                "g1",
                List.of(new GraphView.Node("n1", "demo", "repository", Optional.of("r1"))),
                List.of()
        );

        AnalysisResponseDto dto = AnalysisResponseMapper.from(model, List.of(result), graph);
        assertEquals(AnalysisResponseDto.SCHEMA_VERSION, dto.schemaVersion());
        assertEquals(1, dto.modelStats().fileCount());
        assertEquals(0, dto.modelStats().endpointCount());
        assertTrue(dto.documentation().isEmpty());
        assertTrue(dto.symbols().isEmpty());
        assertEquals(null, dto.metadata());

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(dto);
        AnalysisResponseDto restored = mapper.readValue(json, AnalysisResponseDto.class);

        assertEquals(dto.repository().id(), restored.repository().id());
        assertEquals(dto.results().getFirst().analyzerId(), restored.results().getFirst().analyzerId());
        assertTrue(json.contains("\"schemaVersion\":\"v1\""));
        assertTrue(json.contains("\"documentation\""));
        assertTrue(json.contains("\"symbols\""));
        assertTrue(json.contains("\"metadata\""));
        assertTrue(json.contains("\"endpoints\""));
        assertTrue(json.contains("\"tests\""));
        assertTrue(json.contains("\"traces\""));
        assertTrue(dto.endpoints().isEmpty());
        assertTrue(dto.tests().isEmpty());
        assertTrue(dto.traces().isEmpty());
    }
    @Test
void mapsEndpointCountIntoModelStats() {
    RepositoryModel model = RepositoryModel.builder(Repository.local("r1", "demo", "/tmp/demo"))
            .addFile(new SourceFile("a.java", "java", "h", 10))
            .addEndpoint(new Endpoint(
                    "e1",
                    "GET",
                    "/users",
                    Optional.empty(),
                    Optional.empty(),
                    SourceLocation.ofFile("a.java"),
                    Evidence.of(InferenceMethod.ANNOTATION)
            ))
            .addEndpoint(new Endpoint(
                    "e2",
                    "POST",
                    "/users",
                    Optional.empty(),
                    Optional.empty(),
                    SourceLocation.ofFile("a.java"),
                    Evidence.of(InferenceMethod.ANNOTATION)
            ))
            .build();

    GraphView graph = new GraphView("g1", List.of(), List.of());

    AnalysisResponseDto dto = AnalysisResponseMapper.from(model, List.of(), graph);

    assertEquals(2, dto.modelStats().endpointCount());
    assertEquals(2, dto.endpoints().size());
}
}
