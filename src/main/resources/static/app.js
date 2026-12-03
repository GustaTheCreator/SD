// Connect to the server
var stompClient = null;

function connect() {
    var socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);
    stompClient.connect({}, function(frame) {
        console.log('Connected: ' + frame);
        stompClient.subscribe('/topic/avgResponse', function(messageOutput) {
            var avgResponseDiv = document.getElementById('avgResponse');
            avgResponseDiv.innerText = 'Average Time Response: ' + messageOutput.body + ' ms';
        });
        stompClient.subscribe('/topic/statusBarrels', function(messageOutput) {
            var statusBarrelsDiv = document.getElementById('statusBarrels');
            statusBarrelsDiv.innerText = messageOutput.body;
        });
        stompClient.subscribe('/topic/top1', function(messageOutput) {
            var top1Div = document.getElementById('top1');
            top1Div.innerText = messageOutput.body;
        });
        stompClient.subscribe('/topic/top2', function(messageOutput) {
            var top10Div = document.getElementById('top2');
            if (messageOutput.body == '----') {
                top10Div.innerText = ' ';
            }
            else {
                top10Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top3', function(messageOutput) {
            var top3Div = document.getElementById('top3');
            if (messageOutput.body == '----') {
                top3Div.innerText = ' ';
            }
            else {
                top3Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top4', function(messageOutput) {
            var top4Div = document.getElementById('top4');
            if (messageOutput.body == '----') {
                top4Div.innerText = ' ';
            }
            else {
                top4Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top5', function(messageOutput) {
            var top5Div = document.getElementById('top5');
            if (messageOutput.body == '----') {
                top5Div.innerText = ' ';
            }
            else {
                top5Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top6', function(messageOutput) {
            var top6Div = document.getElementById('top6');
            if (messageOutput.body == '----') {
                top6Div.innerText = ' ';
            }
            else {
                top6Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top7', function(messageOutput) {
            var top7Div = document.getElementById('top7');
            if (messageOutput.body == '----') {
                top7Div.innerText = ' ';
            }
            else {
                top7Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top8', function(messageOutput) {
            var top8Div = document.getElementById('top8');
            if (messageOutput.body == '----') {
                top8Div.innerText = ' ';
            }
            else {
                top8Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top9', function(messageOutput) {
            var top9Div = document.getElementById('top9');
            if (messageOutput.body == '----') {
                top9Div.innerText = ' ';
            }
            else {
                top9Div.innerText = messageOutput.body;
            }
        });
        stompClient.subscribe('/topic/top10', function(messageOutput) {
            var top10Div = document.getElementById('top10');
            if (messageOutput.body == '----') {
                top10Div.innerText = ' ';
            }
            else {
                top10Div.innerText = messageOutput.body;
            }
        });
    },function(error) {
        console.log('STOMP protocol error ' + error);
        // Display error message
        var statusBarrelsDiv = document.getElementById('statusBarrels');
        statusBarrelsDiv.innerText = 'Error connecting to the server.';
        var avgResponseDiv = document.getElementById('avgResponse');
        avgResponseDiv.innerText = 'Please try again later.';
        var top1 = document.getElementById('top1');
        top1.innerText = 'No results';
        var top2 = document.getElementById('top2');
        top2.innerText = ' ';
        var top3 = document.getElementById('top3');
        top3.innerText = ' ';
        var top4 = document.getElementById('top4');
        top4.innerText = ' ';
        var top5 = document.getElementById('top5');
        top5.innerText = ' ';
        var top6 = document.getElementById('top6');
        top6.innerText = ' ';
        var top7 = document.getElementById('top7');
        top7.innerText = ' ';
        var top8 = document.getElementById('top8');
        top8.innerText = ' ';
        var top9 = document.getElementById('top9');
        top9.innerText = ' ';
        var top10 = document.getElementById('top10');
        top10.innerText = ' ';
    });
}

connect();
