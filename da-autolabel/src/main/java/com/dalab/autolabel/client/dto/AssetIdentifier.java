package com.dalab.autolabel.client.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssetIdentifier {
    private String assetId;
    private String provider; // Optional: e.g., GCP, AWS, AZURE, OCI, for context
    // Add other relevant fields that might be needed from catalog to identify/fetch asset details
} 