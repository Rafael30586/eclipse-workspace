package com.rafael;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class NewTypeServlet extends HttpServlet {
	
   
    public NewTypeServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		String typeName = request.getParameter("type-name");
		
		if(typeName.isBlank()) {
			return;
		}
		
		String statement = "INSERT INTO categorization(type_name, standing) VALUES(?,?)";
		
		ServletContext context = request.getServletContext();
		
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(statement);
			preparedStatement.setString(1, typeName);
			preparedStatement.setBoolean(2, true);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	
	}
	
	public void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		Integer definitive = Integer.valueOf(request.getParameter("definitive"));
		Long typeId = Long.valueOf(request.getParameter("type-id"));
		
		if((definitive != 0 && definitive != 1) || definitive == null || typeId == null) {
			return;
		}
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String deleteTypeString = "";
		PreparedStatement preparedStatement;
		
		if(definitive == 0) {
			deleteTypeString = "UPDATE categorization SET standing = False WHERE type_id = ?";
		}

		if(definitive == 1) {
			deleteTypeString = "DELETE FROM cateforization WHERE type_id = ?";
		}
		
		try {
			connection.setAutoCommit(true);
			preparedStatement = connection.prepareStatement(deleteTypeString);
			preparedStatement.setLong(1, typeId);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

}
