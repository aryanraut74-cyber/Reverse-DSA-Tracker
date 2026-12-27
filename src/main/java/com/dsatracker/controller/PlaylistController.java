package com.dsatracker.controller;

import com.dsatracker.dto.PlaylistSummaryDto;
import com.dsatracker.model.PlaylistLecture;
import com.dsatracker.service.PlaylistService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping
    public List<PlaylistSummaryDto> getPlaylists(@RequestParam(required = false) String track) {
        return playlistService.getAllPlaylists(track);
    }

    @GetMapping("/{id}/lectures")
    public List<PlaylistLecture> getLectures(@PathVariable Integer id) {
        return playlistService.getLectures(id);
    }

    @PatchMapping("/{playlistId}/lectures/{lectureId}")
    public PlaylistLecture toggleLecture(
            @PathVariable Integer playlistId,
            @PathVariable Integer lectureId,
            @RequestBody(required = false) Map<String, Boolean> body) {
        Boolean completed = (body != null) ? body.get("completed") : null;
        return playlistService.toggleLecture(playlistId, lectureId, completed);
    }
}
