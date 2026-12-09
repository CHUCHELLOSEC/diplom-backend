package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.NotFoundException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.security.AccessService;
import ru.skypro.homework.service.CommentService;

import java.time.LocalDateTime;

/**
 * Реализация работы с комментариями.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;
    private final AccessService accessService;

    @Override
    @Transactional(readOnly = true)
    public Comments getComments(Integer adId) {
        requireAd(adId);
        return commentMapper.toCommentsDto(commentRepository.findAllByAdIdOrderByCreatedAtAsc(adId));
    }

    @Override
    @Transactional
    public Comment addComment(String email, Integer adId, CreateOrUpdateComment createOrUpdateComment) {
        AdEntity ad = requireAd(adId);
        UserEntity author = accessService.requireUser(email);

        CommentEntity comment = new CommentEntity();
        comment.setAd(ad);
        comment.setAuthor(author);
        comment.setText(createOrUpdateComment.getText());
        comment.setCreatedAt(LocalDateTime.now());
        commentRepository.save(comment);

        log.info("Пользователь {} оставил комментарий к объявлению {}", email, adId);
        return commentMapper.toDto(comment);
    }

    @Override
    @Transactional
    public Comment updateComment(String email, Integer adId, Integer commentId,
                                 CreateOrUpdateComment createOrUpdateComment) {
        CommentEntity comment = findComment(adId, commentId);
        UserEntity currentUser = accessService.requireUser(email);
        accessService.checkCanModify(currentUser, comment.getAuthor());

        comment.setText(createOrUpdateComment.getText());
        commentRepository.save(comment);

        log.info("Пользователь {} обновил комментарий {}", email, commentId);
        return commentMapper.toDto(comment);
    }

    @Override
    @Transactional
    public void deleteComment(String email, Integer adId, Integer commentId) {
        CommentEntity comment = findComment(adId, commentId);
        UserEntity currentUser = accessService.requireUser(email);
        accessService.checkCanModify(currentUser, comment.getAuthor());

        commentRepository.delete(comment);
        log.info("Пользователь {} удалил комментарий {}", email, commentId);
    }

    private AdEntity requireAd(Integer adId) {
        return adRepository.findById(adId)
                .orElseThrow(() -> new NotFoundException("Объявление с id " + adId + " не найдено"));
    }

    private CommentEntity findComment(Integer adId, Integer commentId) {
        CommentEntity comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Комментарий с id " + commentId + " не найден"));
        if (!comment.getAd().getId().equals(adId)) {
            throw new NotFoundException("Комментарий с id " + commentId + " не относится к объявлению " + adId);
        }
        return comment;
    }
}
