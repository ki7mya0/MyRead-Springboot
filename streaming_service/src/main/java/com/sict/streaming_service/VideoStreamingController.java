package com.sict.streaming_service;

import java.io.IOException;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class VideoStreamingController {

    @Autowired
    private StreamingService service;

    @GetMapping(value = "/videos/{title}.mp4", produces = "video/mp4")
    public ResponseEntity<Resource> getVideo(
            @PathVariable String title,
            @RequestHeader(value = "Range", required = false) String rangeHeader) throws IOException {

        Resource video = service.getVideo(title).block();

        if (video == null || !video.exists()) {
            return ResponseEntity.notFound().build();
        }

        long contentLength = video.contentLength();
        long start = 0;
        long end = contentLength - 1;

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            String[] ranges = rangeHeader.substring(6).split("-");
            try {
                start = Long.parseLong(ranges[0]);
                if (ranges.length > 1) {
                    end = Long.parseLong(ranges[1]);
                }
            } catch (NumberFormatException e) {
                start = 0;
                end = contentLength - 1;
            }
        }

        if (start > end) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + contentLength)
                    .build();
        }

        long contentLengthToSend = end - start + 1;

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "video/mp4");
        headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
        headers.set(HttpHeaders.CONTENT_LENGTH, String.valueOf(contentLengthToSend));
        headers.set(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + contentLength);

        InputStream inputStream = video.getInputStream();
        inputStream.skip(start);
        InputStreamResource inputStreamResource = new InputStreamResource(inputStream);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .body(inputStreamResource);
    }
}
