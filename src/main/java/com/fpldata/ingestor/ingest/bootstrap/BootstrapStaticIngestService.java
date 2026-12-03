package com.fpldata.ingestor.ingest.bootstrap;

import org.springframework.stereotype.Service;

import com.fpldata.ingestor.ingest.FplApiClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

//read from the document -> mapper -> writer
@Service
public class BootstrapStaticIngestService {

    private final FplApiClient client;
    private final ObjectMapper json;
    private final BootstrapStaticMapper mapper;
    private final BootstrapStaticWriter writer;

    public BootstrapStaticIngestService(FplApiClient client,
                                        ObjectMapper json,
                                        BootstrapStaticMapper mapper,
                                        BootstrapStaticWriter writer) {
        this.client = client;
        this.json = json;
        this.mapper = mapper;
        this.writer = writer;
    }

    public BootstrapStaticCounts ingest() {
        JsonNode root = json.readTree(client.fetch());
        BootstrapStaticSnapshot snapshot = mapper.toSnapshot(root);
        writer.write(snapshot);

        return new BootstrapStaticCounts(
                snapshot.positions().size(),
                snapshot.teams().size(),
                snapshot.gameweeks().size(),
                snapshot.players().size(),
                snapshot.chips().size(),
                snapshot.phases().size());
    }
}
