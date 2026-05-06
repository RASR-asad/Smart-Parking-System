<template>
  <div class="frontend-about">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <div class="back-button" @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h1>关于我们</h1>
      <div class="placeholder"></div>
    </div>

    <!-- 内容区域 -->
    <div class="about-content">
      <!-- Logo 和版本信息 -->
      <div class="app-info">
        <div class="app-logo">
          <el-icon><OfficeBuilding /></el-icon>
        </div>
        <h2 class="app-name">慧泊停车管理系统</h2>
        <p class="app-version">版本: v1.0.0</p>
        <p class="app-slogan">智能停车，便捷出行</p>
      </div>

      <!-- 系统介绍 -->
      <div class="info-section">
        <div class="section-title">系统介绍</div>
        <div class="section-content">
          <p>慧泊停车管理系统是一款基于现代Web技术开发的智能停车管理解决方案。系统采用前后端分离架构，为用户提供便捷的停车场查询、车位预约、在线支付等服务。</p>
          <p>系统特色：</p>
          <ul>
            <li>实时车位状态查询</li>
            <li>在线预约车位</li>
            <li>智能推荐停车场</li>
            <li>消息实时推送</li>
            <li>数据可视化分析</li>
          </ul>
        </div>
      </div>

      <!-- 开发团队 -->
      <div class="info-section">
        <div class="section-title">开发团队</div>
        <div class="section-content">
          <div class="team-list">
            <div class="team-item">
              <el-icon><User /></el-icon>
              <div class="team-info">
                <span class="team-role">项目负责人</span>
                <span class="team-name">开发团队</span>
              </div>
            </div>
            <div class="team-item">
              <el-icon><User /></el-icon>
              <div class="team-info">
                <span class="team-role">前端开发</span>
                <span class="team-name">Vue.js 技术团队</span>
              </div>
            </div>
            <div class="team-item">
              <el-icon><User /></el-icon>
              <div class="team-info">
                <span class="team-role">后端开发</span>
                <span class="team-name">Spring Boot 技术团队</span>
              </div>
            </div>
            <div class="team-item">
              <el-icon><User /></el-icon>
              <div class="team-info">
                <span class="team-role">UI设计</span>
                <span class="team-name">设计团队</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 联系方式 -->
      <div class="info-section">
        <div class="section-title">联系方式</div>
        <div class="section-content">
          <div class="contact-list">
            <div class="contact-item">
              <el-icon><Phone /></el-icon>
              <span>客服电话: 400-123-4567</span>
            </div>
            <div class="contact-item">
              <el-icon><Message /></el-icon>
              <span>邮箱: support@huibo.com</span>
            </div>
            <div class="contact-item">
              <el-icon><Location /></el-icon>
              <span>地址: 北京市海淀区科技园</span>
            </div>
            <div class="contact-item">
              <el-icon><Clock /></el-icon>
              <span>服务时间: 周一至周日 9:00-18:00</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 技术栈 -->
      <div class="info-section">
        <div class="section-title">技术栈</div>
        <div class="section-content">
          <div class="tech-stack">
            <div class="tech-item">
              <span class="tech-name">前端</span>
              <span class="tech-value">Vue 3 + Element Plus</span>
            </div>
            <div class="tech-item">
              <span class="tech-name">后端</span>
              <span class="tech-value">Spring Boot + MyBatis</span>
            </div>
            <div class="tech-item">
              <span class="tech-name">数据库</span>
              <span class="tech-value">MySQL</span>
            </div>
            <div class="tech-item">
              <span class="tech-name">部署</span>
              <span class="tech-value">Docker + Nginx</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 版权信息 -->
      <div class="copyright">
        <p>© 2024 慧泊停车管理系统 版权所有</p>
        <p>京ICP备XXXXXXXX号</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ArrowLeft, Clock, Location, Message, OfficeBuilding, Phone, User } from '@element-plus/icons-vue';

export default {
  components: {
    ArrowLeft,
    OfficeBuilding,
    User,
    Phone,
    Message,
    Location,
    Clock
  },
  methods: {
    // 返回上一页
    goBack() {
      this.$router.back()
    }
  }
}
</script>

<style lang="scss" scoped>
.frontend-about {
  min-height: 100vh;
  background-color: #f5f7fa;

  .top-nav {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
    background: #2196F3;
    color: white;

    .back-button {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      font-size: 16px;
    }

    h1 {
      font-size: 18px;
      font-weight: 600;
      margin: 0;
    }

    .placeholder {
      width: 60px;
    }
  }

  .about-content {
    padding: 20px;

    .app-info {
      text-align: center;
      padding: 40px 20px;
      background: white;
      border-radius: 12px;
      margin-bottom: 20px;

      .app-logo {
        width: 80px;
        height: 80px;
        background: linear-gradient(135deg, #2196F3 0%, #21CBF3 100%);
        border-radius: 20px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin: 0 auto 20px;

        .el-icon {
          font-size: 40px;
          color: white;
        }
      }

      .app-name {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
        margin: 0 0 8px 0;
      }

      .app-version {
        font-size: 14px;
        color: #909399;
        margin: 0 0 8px 0;
      }

      .app-slogan {
        font-size: 16px;
        color: #409EFF;
        margin: 0;
      }
    }

    .info-section {
      background: white;
      border-radius: 12px;
      margin-bottom: 20px;
      overflow: hidden;

      .section-title {
        padding: 16px 20px;
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        border-bottom: 1px solid #ebeef5;
      }

      .section-content {
        padding: 20px;

        p {
          font-size: 14px;
          color: #606266;
          line-height: 1.8;
          margin: 0 0 12px 0;
        }

        ul {
          margin: 0;
          padding-left: 20px;

          li {
            font-size: 14px;
            color: #606266;
            line-height: 2;
          }
        }

        .team-list {
          .team-item {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px 0;
            border-bottom: 1px solid #ebeef5;

            &:last-child {
              border-bottom: none;
            }

            .el-icon {
              font-size: 24px;
              color: #409EFF;
            }

            .team-info {
              display: flex;
              flex-direction: column;
              gap: 4px;

              .team-role {
                font-size: 12px;
                color: #909399;
              }

              .team-name {
                font-size: 14px;
                color: #303133;
                font-weight: 500;
              }
            }
          }
        }

        .contact-list {
          .contact-item {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px 0;
            border-bottom: 1px solid #ebeef5;

            &:last-child {
              border-bottom: none;
            }

            .el-icon {
              font-size: 20px;
              color: #409EFF;
            }

            span {
              font-size: 14px;
              color: #606266;
            }
          }
        }

        .tech-stack {
          .tech-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px 0;
            border-bottom: 1px solid #ebeef5;

            &:last-child {
              border-bottom: none;
            }

            .tech-name {
              font-size: 14px;
              color: #606266;
            }

            .tech-value {
              font-size: 14px;
              color: #303133;
              font-weight: 500;
            }
          }
        }
      }
    }

    .copyright {
      text-align: center;
      padding: 20px;

      p {
        font-size: 12px;
        color: #909399;
        margin: 0 0 4px 0;
      }
    }
  }
}
</style>
