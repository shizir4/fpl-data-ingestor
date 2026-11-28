package com.fpldata.ingestor.ingest.fpl;


public interface BootstrapStaticClient {

    /** Returns the raw bootstrap-static JSON; throws on a non-2xx response. */
    String fetchBootstrapStatic();
}
