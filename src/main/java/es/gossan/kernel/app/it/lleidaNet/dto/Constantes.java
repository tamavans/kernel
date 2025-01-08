package es.gossan.kernel.app.it.lleidaNet.dto;

public abstract class Constantes {

    public abstract class Request {
        public static final String GET_CONFIG_LIST = "GET_CONFIG_LIST";
        public static final String START_SIGNATURE = "START_SIGNATURE";
        public static final String GET_DOCUMENT = "GET_DOCUMENT";
    }

    public abstract class Response {

        public abstract class StatusCode {
            public static final String SUCCESS = "200";
        }
    }

    public abstract class Config {
        public static final String STATUS_ENABLED = "enabled";
        public static final String STATUS_DISABLED = "disabled";
    }

    public abstract class Signature {

        public abstract class Status {
            public static final String SIGNED = "signed";
            public static final String EVIDENCE_GENERATED = "evidence_generated";
        }
    }

    public abstract class FileGroup {
        public static final String SIGNATORY_EVIDENCE = "signatory_evidence";
        public static final String SIGNATORY_STAMP = "signatory_stamp";
    }
}
