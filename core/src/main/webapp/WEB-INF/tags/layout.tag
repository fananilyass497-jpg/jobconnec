<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="titre" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<fmt:setBundle basename="messages"/>
<!DOCTYPE html>
<html lang="${pageContext.response.locale.language}">
<head>
  <meta charset="UTF-8"/>
  <title><c:out value="${titre}"/></title>
</head>
<body>
  <header>
    <h1><fmt:message key="app.titre"/></h1>
    <t:menu/>
  </header>
  <main>
    <jsp:doBody/>
  </main>
</body>
</html>
