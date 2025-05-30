package com.dalab.autolabel.client.feign;

import com.dalab.autolabel.client.dto.AssetIdentifier; // Assuming a DTO from da-catalog
import com.dalab.autolabel.client.rest.dto.LabelingJobRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "da-catalog", path = "/api/v1/catalog") // Value from da-catalog application properties
public interface AssetCatalogClient {

    // Example: Get assets by connection ID (actual endpoint TBD in da-catalog)
    @GetMapping("/assets")
    List<AssetIdentifier> getAssetsByConnection(@RequestParam("connectionId") String connectionId);

    // Example: Get assets by criteria (actual endpoint TBD in da-catalog)
    @PostMapping("/assets/search") // Assuming a search endpoint
    List<AssetIdentifier> findAssetsByCriteria(@RequestBody Map<String, String> criteria);

    // Example: Get minimal metadata for an asset (actual endpoint TBD in da-catalog)
    @GetMapping("/assets/{assetId}/metadata/technical") // Or a specific slimmed down DTO endpoint
    String getAssetTechnicalMetadata(@PathVariable("assetId") String assetId);

    // Example: Add labels to an asset (actual endpoint TBD in da-catalog)
    @PostMapping("/assets/{assetId}/labels")
    void addLabelsToAsset(@PathVariable("assetId") String assetId, @RequestBody List<String> labels);

    // Example: Remove a label from an asset (actual endpoint TBD in da-catalog)
    @DeleteMapping("/assets/{assetId}/labels/{labelName}")
    void removeLabelFromAsset(@PathVariable("assetId") String assetId, @PathVariable("labelName") String labelName);

} 