<%@ page language="java" contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<fmt:setBundle basename="messages"/>
<fmt:message key="upload.titre" var="titre"/>
<t:layout titre="${titre}">
  <h2><fmt:message key="upload.titre"/></h2>
  <form method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/candidat/documents">
    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>"/>
    <input type="hidden" name="profilId" value="<c:out value='${profilId}'/>"/>
    <label><fmt:message key="upload.type"/>
      <select name="type">
        <option value="CV"><fmt:message key="upload.type.cv"/></option>
        <option value="LETTRE"><fmt:message key="upload.type.lettre"/></option>
        <option value="DIPLOME"><fmt:message key="upload.type.diplome"/></option>
      </select></label>
    <label><fmt:message key="upload.fichier"/>
      <input type="file" name="fichier" accept=".pdf,.jpg,.jpeg,.png"/></label>
    <button type="submit"><fmt:message key="upload.envoyer"/></button>
  </form>
</t:layout>
