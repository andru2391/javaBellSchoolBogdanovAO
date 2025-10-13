package ru.bell.repositories;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.bell.model.Client;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class ClientRepositoryJdbc {
    private final JdbcTemplate jdbcTemplate;

    public ClientRepositoryJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // RowMapper для Client
    private RowMapper<Client> clientRowMapper = new RowMapper<Client>() {
        @Override
        public Client mapRow(ResultSet rs, int rowNum) throws SQLException {
            Client client = new Client();
            client.setId(rs.getInt("id"));
            client.setPassportNumber(rs.getString("passport_number"));
            client.setFullName(rs.getString("full_name"));
            client.setTelephoneNumber(rs.getString("telephone_number"));
            return client;
        }
    };

    public Client save(Client client) {
        if (client.getId() == 0) {
            String sql = "INSERT INTO clients (passport_number, full_name, telephone_number) " +
                    "VALUES (?, ?, ?) RETURNING id";

            Integer generatedId = jdbcTemplate.queryForObject(sql, Integer.class,
                    client.getPassportNumber(),
                    client.getFullName(),
                    client.getTelephoneNumber());

            client.setId(generatedId);
            return client;
        } else {
            // UPDATE
            String sql = "UPDATE clients SET passport_number = ?, full_name = ?, telephone_number = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    client.getPassportNumber(),
                    client.getFullName(),
                    client.getTelephoneNumber(),
                    client.getId());
            return client;
        }
    }

   /* // Сохранить клиента (возвращает клиента с ID)
    public Client save(Client client) {
        if (client.getId() == 0) {
            // INSERT
            String sql = "INSERT INTO clients (passport_number, full_name, telephone_number) VALUES (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, client.getPassportNumber());
                ps.setString(2, client.getFullName());
                ps.setString(3, client.getTelephoneNumber());
                return ps;
            }, keyHolder);

            client.setId(keyHolder.getKey().intValue());
            return client;
        } else {
            // UPDATE
            String sql = "UPDATE clients SET passport_number = ?, full_name = ?, telephone_number = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    client.getPassportNumber(),
                    client.getFullName(),
                    client.getTelephoneNumber(),
                    client.getId());
            return client;
        }
    }*/

    // Найти по ID
    public Client findById(Integer id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, clientRowMapper, id);
        } catch (Exception e) {
            return null;
        }
    }

    // Найти по паспорту
    public Client findByPassportNumber(String passportNumber) {
        String sql = "SELECT * FROM clients WHERE passport_number = ?";
        try {
            return jdbcTemplate.queryForObject(sql, clientRowMapper, passportNumber);
        } catch (Exception e) {
            return null;
        }
    }

    // Все клиенты
    public List<Client> findAll() {
        String sql = "SELECT * FROM clients";
        return jdbcTemplate.query(sql, clientRowMapper);
    }

    // Комбинированный поиск (аналог findByExactMatch)
    public List<Client> findByExactMatch(String searchTerm) {
        String sql = "SELECT * FROM clients WHERE full_name = ? OR passport_number = ? OR telephone_number = ?";
        return jdbcTemplate.query(sql, clientRowMapper, searchTerm, searchTerm, searchTerm);
    }

    // Проверка существования паспорта
    public boolean existsByPassportNumber(String passportNumber) {
        String sql = "SELECT COUNT(*) FROM clients WHERE passport_number = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, passportNumber);
        return count != null && count > 0;
    }

}