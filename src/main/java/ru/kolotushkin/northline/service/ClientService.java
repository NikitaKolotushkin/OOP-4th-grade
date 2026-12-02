package ru.kolotushkin.northline.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kolotushkin.northline.exception.BusinessRuleException;
import ru.kolotushkin.northline.exception.ClientNotFoundException;
import ru.kolotushkin.northline.model.dto.ClientRequest;
import ru.kolotushkin.northline.model.dto.ClientResponse;
import ru.kolotushkin.northline.model.entity.Client;
import ru.kolotushkin.northline.repository.ClientRepository;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll().stream()
                .sorted(Comparator.comparing(Client::getFullName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    public ClientResponse create(ClientRequest request) {
        if (clientRepository.existsByEmailIgnoreCase(request.email().trim())) {
            throw new BusinessRuleException("Клиент с таким email уже существует");
        }
        return toResponse(clientRepository.save(new Client(request.fullName(), request.email())));
    }

    public ClientResponse update(Long id, ClientRequest request) {
        Client client = findEntity(id);
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), id)) {
            throw new BusinessRuleException("Другой клиент с таким email уже существует");
        }
        client.updateDetails(request.fullName(), request.email());
        return toResponse(clientRepository.save(client));
    }

    public void delete(Long id) {
        Client client = findEntity(id);
        if (!client.getBookings().isEmpty()) {
            throw new BusinessRuleException("Нельзя удалить клиента с историей бронирований");
        }
        clientRepository.delete(client);
    }

    private Client findEntity(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new ClientNotFoundException(id));
    }

    private ClientResponse toResponse(Client client) {
        return new ClientResponse(client.getId(), client.getFullName(), client.getEmail());
    }
}
