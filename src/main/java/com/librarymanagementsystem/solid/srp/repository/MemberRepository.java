package com.librarymanagementsystem.solid.srp.repository;

import com.librarymanagementsystem.database.DatabaseConnection;
import com.librarymanagementsystem.model.GuestMember;
import com.librarymanagementsystem.model.Member;
import com.librarymanagementsystem.model.StudentMember;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Reason to change: how members are stored, including the member_type column. */
public class MemberRepository {

    public void save(Member member) {
        String sql = "INSERT INTO members (member_id, name, email, member_type) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getName());
            statement.setString(3, member.getEmail());
            statement.setString(4, member instanceof StudentMember ? "STUDENT" : "GUEST");
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public Optional<Member> findById(String memberId) {
        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    public List<Member> findAll() {
        String sql = "SELECT * FROM members";
        List<Member> members = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                members.add(mapRow(resultSet));
            }
            return members;

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    static Member mapRow(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString("member_id");
        String name = resultSet.getString("name");
        String email = resultSet.getString("email");

        return "STUDENT".equals(resultSet.getString("member_type"))
                ? new StudentMember(id, name, email)
                : new GuestMember(id, name, email);
    }
}
