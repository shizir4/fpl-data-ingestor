package com.fpldata.ingestor.ingest;

import org.springframework.stereotype.Service;

import com.fpldata.ingestor.ingest.fpl.BootstrapStaticClient;
import com.fpldata.ingestor.ingest.fpl.BootstrapStaticMapper;
import com.fpldata.ingestor.ingest.fpl.BootstrapStaticSnapshot;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class BootstrapStaticIngestService {

    private final BootstrapStaticClient client;
    private final ObjectMapper json;
    private final BootstrapStaticMapper mapper;
    private final BootstrapStaticWriter writer;

    /** Returns the number of teams written. */
    public int ingest() {
        JsonNode root = json.readTree(client.fetchBootstrapStatic()); //read from http
        BootstrapStaticSnapshot snapshot = mapper.toSnapshot(root); //convert data
        return writer.write(snapshot); //write
    }
}
