package com.example.todoapp.service;

import com.example.todoapp.dao.TaskDao;
import com.example.todoapp.dto.CreateTaskDto;
import com.example.todoapp.dto.ErrorDto;
import com.example.todoapp.dto.UpdateTaskDto;
import com.example.todoapp.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);
    private final TaskDao dao;

    public TaskService(TaskDao dao) {
        this.dao = dao;
    }

    public List<ErrorDto> validate(CreateTaskDto dto) {
        List<ErrorDto> errors = new ArrayList<>();
        if (dto.title == null || dto.title.isBlank())
            errors.add(new ErrorDto("title", "Le titre est obligatoire."));
        else if (dto.title.length() > 50)
            errors.add(new ErrorDto("title", "Le titre ne doit pas dépasser 50 caractères."));

        if (dto.description == null || dto.description.isBlank())
            errors.add(new ErrorDto("description", "La description est obligatoire."));
        else if (dto.description.length() > 255)
            errors.add(new ErrorDto("description", "La description ne doit pas dépasser 255 caractères."));

        return errors;
    }

    public List<ErrorDto> validate(UpdateTaskDto dto) {
        List<ErrorDto> errors = new ArrayList<>();
        if (dto.title == null || dto.title.isBlank())
            errors.add(new ErrorDto("title", "Le titre est obligatoire."));
        else if (dto.title.length() > 50)
            errors.add(new ErrorDto("title", "Le titre ne doit pas dépasser 50 caractères."));

        if (dto.description == null || dto.description.isBlank())
            errors.add(new ErrorDto("description", "La description est obligatoire."));
        else if (dto.description.length() > 255)
            errors.add(new ErrorDto("description", "La description ne doit pas dépasser 255 caractères."));

        return errors;
    }

    public Task create(CreateTaskDto dto) {
        Task task = new Task(null, dto.title, dto.description, false);
        return dao.save(task);
    }

    public List<Task> findAll(boolean todoOnly) {
        List<Task> all = dao.findAll();
        if (todoOnly) return all.stream().filter(t -> !t.done()).toList();
        return all;
    }

    public Optional<Task> findById(int id) {
        return dao.findById(id);
    }

    public boolean update(int id, UpdateTaskDto dto) {
        if (dao.findById(id).isEmpty()) return false;
        dao.update(new Task(id, dto.title, dto.description, dto.done));
        return true;
    }

    public boolean deleteById(int id) {
        return dao.deleteById(id);
    }

    public void deleteAll() {
        dao.deleteAll();
    }

    public int count() {
        return dao.count();
    }
}