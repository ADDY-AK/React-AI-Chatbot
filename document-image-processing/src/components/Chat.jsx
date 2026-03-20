import { GoogleGenAI } from "@google/genai";
import './Chat.css'
import { useState } from 'react'

function Chat({file}) {
    const ai = new GoogleGenAI({ apiKey: "AIzaSyDJmqhnzvFmZvqlpMSCpvAM2WkVlKgjino"});
    const [messages, setMessages] = useState([]);
    const [input, setInput] = useState("");

    async function handleSendMessage(){
        if(input.length) {
            let chatMessages = [...messages, {role: "user", text: input}, {role: "loader", text: ""}];
            setInput("");
            setMessages(chatMessages);

            try {
            const contents = [
        { text: `Answer this question about the attached document: ${input}.
                    Answer as a chatbot with short messages and text only (no markdowns, tags or symbols)
                    Chat history: ${JSON.stringify(messages)}` },
        {
            inlineData: {
                mimeType: file.type,
                data: file.file
            }
        }
    ];

    const response = await ai.models.generateContent({
        model: "gemini-2.5-flash",
        contents: contents
    });
    chatMessages = [...chatMessages.filter((msg)=>msg.role != 'loader'), {role: "model", text: response.text}]
    setMessages(chatMessages);
    
} catch (error) {
    chatMessages = [...chatMessages.filter((msg)=>msg.role != 'loader'), {role: "error", text: "Error sending messages, please try again later."}]
                setMessages(chatMessages);
                console.log(error);
}
        }
    }

    return (
      <section className="chat-window">
        <h2>Chat</h2>
        {
            messages.length ?
            <div className="chat">
                {
                    messages.map((msg,idx)=>(
                        <div className={msg.role} key={idx}>
                            <p>{msg.text}</p>
                        </div>
                    ))
                }
            </div> :
            ''
        }
        
        <div className="input-area">
            <input 
                value={input}
                onChange={(e)=>setInput(e.target.value)}
                type="text"
                placeholder="Ask any question about the uploaded document..."
            />
            <button onClick={handleSendMessage}>Send</button>
        </div>
      </section>
    )
  }
  
  export default Chat
  