package com.librarymanagementsystem.repository;

import com.librarymanagementsystem.database.ConnectionProvider;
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
public class MemberRepository implements MemberStore {

    private final ConnectionProvider connections;

    public MemberRepository(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public void save(Member member) {
        String sql = "INSERT INTO members (member_id, name, email, member_type) VALUES (?, ?, ?, ?)";
        String memberType = requireMemberType(member);

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getName());
            statement.setString(3, member.getEmail());
            statement.setString(4, memberType);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public Optional<Member> findById(String memberId) {
        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection connection = connections.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, memberId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public List<Member> findAll() {
        String sql = "SELECT * FROM members";
        List<Member> members = new ArrayList<>();

        try (Connection connection = connections.openConnection();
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

    private static String requireMemberType(Member member) {
        if (member == null || member.getMemberType() == null || member.getMemberType().isBlank()) {
            throw new IllegalArgumentException("Member type must not be blank.");
        }
        return member.getMemberType();
    }

    static Member mapRow(ResultSet resultSet) throws SQLException {
        String id = resultSet.getString("member_id");
        String name = resultSet.getString("name");
        String email = resultSet.getString("email");
        String memberType = resultSet.getString("member_type");

        if ("STUDENT".equals(memberType)) {
            return new StudentMember(id, name, email);
        }
        if ("GUEST".equals(memberType)) {
            return new GuestMember(id, name, email);
        }
        throw new IllegalArgumentException("Unsupported member_type in database: " + memberType);
    }
}
