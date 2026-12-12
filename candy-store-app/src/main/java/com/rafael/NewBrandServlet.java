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


public class NewBrandServlet extends HttpServlet {
	
    public NewBrandServlet() {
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
		
		
		String brandName = request.getParameter("brand-name");
		
		if(brandName.isBlank()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
			return;
		}
		
		String insertNewBrandString = "INSERT INTO brands(brand_name, standing) VALUES(?,?)";
		
		ServletContext context = request.getServletContext();
		
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		
		try {
			connection.setAutoCommit(false);
			
			PreparedStatement insertNewBrandStatement = connection.prepareStatement(insertNewBrandString);
			insertNewBrandStatement.setString(1,brandName);
			insertNewBrandStatement.setBoolean(2, true);
			insertNewBrandStatement.executeUpdate();
			
			connection.commit();
			response.setStatus(HttpServletResponse.SC_CREATED);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			response.sendError(HttpServletResponse.SC_BAD_REQUEST);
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
		Long brandId = Long.valueOf(request.getParameter("brand-id"));
		
		if((definitive != 0 && definitive != 1) || definitive == null || brandId == null) {
			return;
		}
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String deleteBrandString = "";
		PreparedStatement preparedStatement;
		
		if(definitive == 0) {
			deleteBrandString = "UPDATE brands SET standing = False WHERE id = ?";
		}

		if(definitive == 1) {
			deleteBrandString = "DELETE FROM brands WHERE id = ?";
		}
		
		try {
			connection.setAutoCommit(true);
			preparedStatement = connection.prepareStatement(deleteBrandString);
			preparedStatement.setLong(1, brandId);
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
			
		}
	}
	
	public void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		
		Long brandId = Long.valueOf(request.getParameter("brand-id"));
		String newName = request.getParameter("new-name");
		Boolean recoverBrand = Boolean.valueOf(request.getParameter("recover-brand"));
		
		ServletContext context = request.getServletContext();
		Connection connection = (Connection)context.getAttribute("dbConnection");
		
		String editBrandString = "";
		
		if(!recoverBrand) {
			editBrandString = "UPDATE brands SET brand_name = ? WHERE id = ?";
		}else {
			editBrandString = "UPDATE brands SET standing = True WHERE id = ?";
		}
		
		try {
			PreparedStatement preparedStatement = connection.prepareStatement(editBrandString);
			connection.setAutoCommit(true);
			
			if(!recoverBrand) {
				preparedStatement.setString(1, newName);
				preparedStatement.setLong(2, brandId);
			}else {
				preparedStatement.setLong(1, brandId);
			}
			
			preparedStatement.executeUpdate();
		} catch (SQLException e) {
			
			e.printStackTrace();
		}
		
	}
	
	public void doOptions(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		response.setHeader(
	            "Access-Control-Allow-Origin",
	            "*"
	        );
		response.setHeader(
	            "Access-Control-Allow-Methods",
	            "GET, POST, PUT, DELETE, OPTIONS"
	        );
		response.setStatus(HttpServletResponse.SC_OK);
	}

}
